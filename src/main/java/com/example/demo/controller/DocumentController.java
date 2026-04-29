package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.Document;
import com.example.demo.entity.DocumentChunk;
import com.example.demo.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/document")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @PostMapping("/upload")
    public Result uploadDocument(
            @RequestParam String title,
            @RequestParam("file") MultipartFile file) {
        try {
            String result = documentService.uploadDocument(title, file);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("上传失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result listDocuments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Document> page = new Page<>(pageNum, pageSize);
        Page<Document> result = documentService.page(page,
            new LambdaQueryWrapper<Document>().orderByDesc(Document::getCreateTime));
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result getDocumentDetail(@PathVariable Long id) {
        Document document = documentService.getById(id);
        if (document == null) {
            return Result.fail("文档不存在");
        }
        return Result.success(document);
    }

    @GetMapping("/chunks/{documentId}")
    public Result getDocumentChunks(@PathVariable Long documentId) {
        List<DocumentChunk> chunks = documentService.getChunksByDocumentId(documentId);
        return Result.success(chunks);
    }

    @GetMapping("/search")
    public Result searchDocuments(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "10") int topK) {
        List<DocumentChunk> chunks = documentService.searchByKeyword(keyword, topK);
        return Result.success(chunks);
    }

    @PostMapping("/chat")
    public Result chat(@RequestParam String question) {
        try {
            String answer = documentService.chat(question);
            return Result.success(answer);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("智能问答失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result deleteDocument(@PathVariable Long id) {
        documentService.removeById(id);
        return Result.success("删除成功");
    }
}
