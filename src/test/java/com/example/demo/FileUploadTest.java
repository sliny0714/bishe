package com.example.demo;

import com.example.demo.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@SpringBootTest
public class FileUploadTest {

    @Autowired
    private FileService fileService;

    @Test
    public void testFileUpload() throws IOException {
        // 创建一个模拟的MultipartFile
        MultipartFile file = new MockMultipartFile(
                "test.txt",
                "test.txt",
                "text/plain",
                "Test file content".getBytes()
        );

        // 调用文件上传方法
        String fileName = fileService.uploadFile(file);
        System.out.println("Uploaded file name: " + fileName);

        // 验证文件是否上传成功
        assert fileName != null;
        
        // 检查文件是否存在
        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        File uploadedFile = new File(uploadDir + fileName);
        assert uploadedFile.exists();
        
        // 清理测试文件
        uploadedFile.delete();
        System.out.println("File upload test passed!");
    }
}
