package com.baixiagu.takeout.file.service;

import com.baixiagu.takeout.file.vo.UploadResultVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件业务接口
 */
public interface FileService {

    /**
     * 上传单个图片，返回相对 URL
     */
    UploadResultVO upload(MultipartFile file, String bizType);
}
