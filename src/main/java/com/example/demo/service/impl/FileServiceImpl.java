package com.example.demo.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import com.example.demo.service.FileService;

@Service
public class FileServiceImpl implements FileService {

    // 🔥 固定上传到项目根目录的 uploads 文件夹，绝对路径！
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    @Override
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            System.out.println("文件为空");
            return null;
        }

        try {
            // 1. 创建文件夹
            File folder = new File(UPLOAD_DIR);
            if (!folder.exists()) {
                folder.mkdirs(); // 自动创建
            }

            // 2. 生成文件名
            String originalFilename = file.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_" + originalFilename;
            File dest = new File(UPLOAD_DIR + fileName);

            // 3. 保存文件
            file.transferTo(dest);

            System.out.println("✅ 文件保存成功！路径 = " + dest.getAbsolutePath());
            return fileName; // 只返回文件名，前端拼接访问
        } catch (IOException e) {
            System.err.println("❌ 文件保存失败：" + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}