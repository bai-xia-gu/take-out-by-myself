package com.baixiagu.takeout.file.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * 存储抽象：本地磁盘 / 以后换 OSS
 */
public interface StorageService {

    /**
     * 保存文件并返回对外可访问的相对路径（/static/...）
     *
     * @param file      上传的文件
     * @param bizType   业务类型，决定子目录（PRODUCT / REVIEW / REFUND / AVATAR）
     * @param extension 小写扩展名，如 jpg
     */
    String store(MultipartFile file, String bizType, String extension);
}
