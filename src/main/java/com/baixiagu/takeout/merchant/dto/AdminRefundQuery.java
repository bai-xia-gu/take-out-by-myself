package com.baixiagu.takeout.merchant.dto;


import com.baixiagu.takeout.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdminRefundQuery extends PageQuery {

    /** PENDING_REVIEW / REFUNDED / REJECTED，不传为全部 */
    private String status;
}
