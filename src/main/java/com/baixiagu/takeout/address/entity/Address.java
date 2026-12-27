package com.baixiagu.takeout.address.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收货地址实体
 */
@Data
public class Address {

    private Long id;
    private Long userId;
    private String receiverName;
    private String phone;
    private String detail;
    private Integer isDefault;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
