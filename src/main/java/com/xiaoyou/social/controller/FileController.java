package com.xiaoyou.social.controller;

import com.xiaoyou.social.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class FileController {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @PostMapping("/image")
    public Result<List<String>> uploadImages(@RequestParam("files") MultipartFile[] files) {
        List<String> urls = new ArrayList<>();
        
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                String url = saveFile(file);
                if (url != null) {
                    urls.add(url);
                }
            }
        }
        
        return Result.success(urls);
    }

    @PostMapping("/single")
    public Result<String> uploadSingleFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件为空");
        }
        
        String url = saveFile(file);
        if (url == null) {
            return Result.error("文件上传失败");
        }
        
        return Result.success(url);
    }

    private String saveFile(MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String relativePath = datePath + "/" + UUID.randomUUID().toString().replace("-", "") + extension;
            
            File destFile = new File(uploadPath + relativePath);
            if (!destFile.getParentFile().exists()) {
                destFile.getParentFile().mkdirs();
            }
            
            file.transferTo(destFile);
            
            return urlPrefix + relativePath.replace("\\", "/");
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
