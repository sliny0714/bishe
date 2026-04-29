package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Document;
import com.example.demo.entity.DocumentChunk;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService extends IService<Document> {

    String uploadDocument(String title, MultipartFile file) throws Exception;

    List<DocumentChunk> getChunksByDocumentId(Long documentId);

    List<DocumentChunk> searchByVector(float[] queryVector, int topK);

    List<DocumentChunk> searchByKeyword(String keyword, int topK);

    String chat(String question);
}
