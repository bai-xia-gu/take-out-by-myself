package com.baixiagu.takeout.file.controller;

import com.baixiagu.takeout.common.Result;
import com.baixiagu.takeout.file.service.FileService;
import com.baixiagu.takeout.file.vo.UploadResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图片上传，字段 file + bizType
 */
@Tag(name = "文件")
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @Operation(summary = "上传图片")
    @PostMapping
    public Result<UploadResultVO> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam("bizType") String bizType) {
        return Result.ok(fileService.upload(file, bizType));
    }
}
