package com.baixiagu.takeout.file.service.impl;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import com.baixiagu.takeout.file.service.FileService;
import com.baixiagu.takeout.file.storage.StorageService;
import com.baixiagu.takeout.file.vo.UploadResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    /** 接口文档 2.6 允许的业务类型，决定落盘子目录 */
    private static final Set<String> BIZ_TYPES = Set.of("REVIEW", "REFUND", "PRODUCT", "AVATAR");
    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_SIZE = 5L * 1024 * 1024;

    private final StorageService storageService;

    @Override
    public UploadResultVO upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_MISSING, "请选择要上传的文件");
        }
        if (bizType == null || !BIZ_TYPES.contains(bizType)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "bizType 不合法");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException(ErrorCode.FILE_TOO_LARGE);
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!EXTENSIONS.contains(extension)) {
            throw new BizException(ErrorCode.FILE_TYPE_NOT_ALLOWED);
        }
        return UploadResultVO.builder()
                .url(storageService.store(file, bizType, extension))
                .build();
    }

    private String extensionOf(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
