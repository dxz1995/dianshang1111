package com.merchant.api.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务接口（模拟 OSS）
 * <p>
 * 预留扩展：可替换为腾讯云 COS / 阿里 OSS 实现。
 */
public interface FileStorageService {

    /**
     * 上传文件到对象存储（当前模拟为本地存储）
     * @param file 上传的文件
     * @return 可访问的 URL
     */
    String uploadImage(MultipartFile file);
}
