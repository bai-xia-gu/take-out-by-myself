package com.baixiagu.takeout.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预览不通过的原因 {code, hint}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreviewBlockerVO {

    private int code;
    private String hint;
}
