package com.baixiagu.takeout.address.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 地址返回对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressVO {

    private String addressId;
    private String receiverName;
    private String phone;
    private String detail;
    private boolean isDefault;
}
