package com.merchant.api.service.impl;

import com.merchant.api.common.BizException;
import com.merchant.api.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * 文件存储服务实现（模拟 OSS）
 * <p>
 * 当前将文件存储在本地磁盘，通过静态资源映射对外提供访问。
 * 后续可替换为腾讯云 COS / 阿里云 OSS SDK 实现，接口不变。
 */
@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /** 允许的图片类型 */
    private static final String[] ALLOWED_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};

    @Override
    public String uploadImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw BizException.badRequest("上传文件不能为空");
        }

        // 文件大小校验
        if (file.getSize() > maxSize) {
            throw BizException.badRequest("文件大小不能超过 " + (maxSize / 1024 / 1024) + "MB");
        }

        // 文件类型校验
        String contentType = file.getContentType();
        boolean allowed = false;
        for (String type : ALLOWED_TYPES) {
            if (type.equalsIgnoreCase(contentType)) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            throw BizException.badRequest("不支持的图片类型，仅支持 JPG/PNG/GIF/WebP");
        }

        try {
            // 确保上传目录存在
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

            // 保存文件
            Path targetPath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            String url = urlPrefix + "/" + fileName;
            log.info("文件上传成功: {} -> {}", originalName, url);
            return url;

        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败，请稍后重试", e);
        }
    }
}
