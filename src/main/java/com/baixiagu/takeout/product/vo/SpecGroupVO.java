package com.baixiagu.takeout.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 规格组返回对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecGroupVO {

    private String groupId;
    private String name;
    /** SINGLE / MULTI */
    private String type;
    private boolean required;
    private List<SpecOptionVO> options;
}
