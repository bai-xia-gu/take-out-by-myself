package com.baixiagu.takeout.merchant.dto;

import lombok.Data;

@Data
public class AdminSpecRow {

    private Long groupId;
    private Long productId;
    private String groupName;
    private String type;
    private Boolean required;
    private Integer groupSort;
    private Long optionId;
    private String optionName;
    private Integer priceDelta;
    private Integer optionSort;
}
