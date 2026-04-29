package com.example.demo.service.impl;

import com.alibaba.dashscope.embeddings.TextEmbedding;
import com.alibaba.dashscope.embeddings.TextEmbeddingParam;
import com.alibaba.dashscope.embeddings.TextEmbeddingResult;
import com.alibaba.dashscope.embeddings.TextEmbeddingResultItem;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.Document;
import com.example.demo.entity.DocumentChunk;
import com.example.demo.mapper.DocumentChunkMapper;
import com.example.demo.mapper.DocumentMapper;
import com.example.demo.service.DocumentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {

    @Value("${ai.tongyi.api-key}")
    private String apiKey;

    @Value("${ai.tongyi.model}")
    private String model;

    private static final String EMBEDDING_MODEL = "text-embedding-v4";
    private static final int EMBEDDING_DIMENSION = 1536;
    private static final int CHUNK_SIZE = 500;

    private final TextEmbedding textEmbedding;
    private final Generation generation;
    private final ObjectMapper objectMapper;

    @Autowired
    private DocumentChunkMapper chunkMapper;

    public DocumentServiceImpl() {
        this.textEmbedding = new TextEmbedding();
        this.generation = new Generation();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadDocument(String title, MultipartFile file) throws Exception {
        String content = extractTextFromFile(file);

        Document document = new Document();
        document.setTitle(title);
        document.setContent(content);
        document.setCreateTime(LocalDateTime.now());
        save(document);

        List<String> chunks = splitIntoChunks(content);

        for (String chunkContent : chunks) {
            float[] embedding = getEmbedding(chunkContent);
            String embeddingJson = objectMapper.writeValueAsString(embedding);

            DocumentChunk chunk = new DocumentChunk();
            chunk.setDocumentId(document.getId());
            chunk.setContent(chunkContent);
            chunk.setEmbedding(embeddingJson);
            chunk.setCreateTime(LocalDateTime.now());
            chunkMapper.insert(chunk);
        }

        return "文档上传成功，已分片 " + chunks.size() + " 段并生成向量";
    }

    @Override
    public List<DocumentChunk> getChunksByDocumentId(Long documentId) {
        return chunkMapper.selectList(
            new LambdaQueryWrapper<DocumentChunk>()
                .eq(DocumentChunk::getDocumentId, documentId)
                .orderByAsc(DocumentChunk::getId)
        );
    }

    @Override
    public List<DocumentChunk> searchByVector(float[] queryVector, int topK) {
        List<DocumentChunk> allChunks = chunkMapper.selectList(
            new LambdaQueryWrapper<DocumentChunk>().isNotNull(DocumentChunk::getEmbedding)
        );

        List<DocumentChunk> scored = allChunks.stream().map(chunk -> {
            try {
                float[] chunkEmbedding = objectMapper.readValue(chunk.getEmbedding(), float[].class);
                float similarity = cosineSimilarity(queryVector, chunkEmbedding);
                chunk.setEmbedding(String.valueOf(similarity));
                return chunk;
            } catch (Exception e) {
                chunk.setEmbedding("0");
                return chunk;
            }
        }).sorted((a, b) -> {
            try {
                return Float.compare(
                    Float.parseFloat(b.getEmbedding()),
                    Float.parseFloat(a.getEmbedding())
                );
            } catch (Exception e) {
                return 0;
            }
        }).limit(topK).collect(Collectors.toList());

        for (DocumentChunk chunk : scored) {
            chunk.setEmbedding(null);
        }
        return scored;
    }

    @Override
    public List<DocumentChunk> searchByKeyword(String keyword, int topK) {
        return chunkMapper.selectList(
            new LambdaQueryWrapper<DocumentChunk>()
                .like(DocumentChunk::getContent, keyword)
                .orderByDesc(DocumentChunk::getCreateTime)
                .last("LIMIT " + topK)
        );
    }

    @Override
    public String chat(String question) {
        try {
            float[] queryEmbedding = getEmbedding(question);
            List<DocumentChunk> relevantChunks = searchByVector(queryEmbedding, 5);

            if (relevantChunks.isEmpty()) {
                return "抱歉，我在知识库中没有找到与您问题相关的内容。";
            }

            StringBuilder context = new StringBuilder();
            context.append("参考知识库内容：\n\n");
            for (int i = 0; i < relevantChunks.size(); i++) {
                DocumentChunk chunk = relevantChunks.get(i);
                context.append("【").append(i + 1).append("】")
                       .append(chunk.getContent())
                       .append("\n\n");
            }
            context.append("请根据以上参考内容回答用户问题。");

            String prompt = buildChatPrompt(question, context.toString());
            String answer = callTongyiForChat(prompt);

            return answer;
        } catch (Exception e) {
            e.printStackTrace();
            return "抱歉，AI服务暂时不可用：" + e.getMessage();
        }
    }

    private String extractTextFromFile(MultipartFile file) throws Exception {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    private List<String> splitIntoChunks(String content) {
        List<String> chunks = new ArrayList<>();
        if (content == null || content.isEmpty()) {
            return chunks;
        }

        String[] sentences = content.split("[。！？\n]");
        StringBuilder currentChunk = new StringBuilder();

        for (String sentence : sentences) {
            if (currentChunk.length() + sentence.length() > CHUNK_SIZE) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk = new StringBuilder();
                }
            }
            currentChunk.append(sentence).append("。");
        }

        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }

    private float[] getEmbedding(String text) {
        try {
            TextEmbeddingParam param = TextEmbeddingParam.builder()
                    .apiKey(apiKey)
                    .model(EMBEDDING_MODEL)
                    .text(text)
                    .build();

            TextEmbeddingResult result = textEmbedding.call(param);
            TextEmbeddingResultItem item = result.getOutput().getEmbeddings().get(0);

            float[] embedding = new float[EMBEDDING_DIMENSION];
            List<Double> vector = item.getEmbedding();

            for (int i = 0; i < Math.min(vector.size(), EMBEDDING_DIMENSION); i++) {
                embedding[i] = vector.get(i).floatValue();
            }

            return embedding;
        } catch (Exception e) {
            e.printStackTrace();
            return new float[EMBEDDING_DIMENSION];
        }
    }

    private float cosineSimilarity(float[] vecA, float[] vecB) {
        float dotProduct = 0;
        float normA = 0;
        float normB = 0;
        for (int i = 0; i < vecA.length; i++) {
            dotProduct += vecA[i] * vecB[i];
            normA += vecA[i] * vecA[i];
            normB += vecB[i] * vecB[i];
        }
        return dotProduct / ((float) Math.sqrt(normA) * (float) Math.sqrt(normB) + 1e-10f);
    }

    private String buildChatPrompt(String question, String context) {
        return "你是一个智能助手，根据提供的参考内容回答用户问题。\n\n" +
               "参考内容：\n" + context + "\n\n" +
               "用户问题：" + question + "\n\n" +
               "请根据参考内容给出准确、简洁的回答。如果参考内容中没有相关信息，请如实说明。";
    }

    private String callTongyiForChat(String prompt) {
        try {
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(prompt)
                    .build();

            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(Collections.singletonList(userMsg))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();

            GenerationResult result = generation.call(param);
            return result.getOutput().getChoices().get(0).getMessage().getContent();
        } catch (Exception e) {
            e.printStackTrace();
            return "AI服务调用失败：" + e.getMessage();
        }
    }
}
