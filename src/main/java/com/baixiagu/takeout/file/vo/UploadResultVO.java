package com.baixiagu.takeout.file.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 上传返回 {url}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResultVO {

    /** 相对路径，如 /static/product/20261128/9f2c8a1b.jpg */
    private String url;
}
