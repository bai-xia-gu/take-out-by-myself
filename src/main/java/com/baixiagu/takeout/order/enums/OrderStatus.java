package com.baixiagu.takeout.order.enums;

/**
 * 订单状态：待支付/待接单/制作中/配送中/已完成/已取消
 */
public enum OrderStatus {

    PENDING_PAYMENT("待支付"),
    PENDING_ACCEPT("待接单"),
    PREPARING("制作中"),
    DELIVERING("派送中"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String text;

    OrderStatus(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    /** 查不到就原样返回，避免历史脏状态让整个列表 500 */
    public static String textOf(String status) {
        for (OrderStatus value : values()) {
            if (value.name().equals(status)) {
                return value.getText();
            }
        }
        return status;
    }
}
