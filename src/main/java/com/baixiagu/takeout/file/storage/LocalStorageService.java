package com.baixiagu.takeout.file.storage;

import com.baixiagu.takeout.common.BizException;
import com.baixiagu.takeout.common.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 本地磁盘存储，写入 takeout.storage.root
 */
@Component
public class LocalStorageService implements StorageService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Value("${takeout.storage.root:./uploads}")
    private String root;

    @Override
    public String store(MultipartFile file, String bizType, String extension) {
        String day = LocalDate.now().format(DAY);
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path dir = Paths.get(root, bizType, day);
        try {
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(filename));
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "图片保存失败");
        }
        // 对外统一用相对路径，换域名/端口不用洗数据
        return "/static/" + bizType + "/" + day + "/" + filename;
    }
}
