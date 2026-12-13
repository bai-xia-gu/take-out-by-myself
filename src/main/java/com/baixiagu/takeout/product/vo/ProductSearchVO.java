package com.baixiagu.takeout.product.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class ProductSearchVO {

    private String productId;
    private String name;
    private String imageUrl;
    private String description;
    private int price;
    private boolean priceFrom;
    private int monthSales;
    private String status;
    private boolean soldOut;
    private String shopId;
    private String shopName;
    private String shopBusinessStatus;
}
