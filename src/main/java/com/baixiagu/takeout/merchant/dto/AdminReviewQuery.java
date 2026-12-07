package com.baixiagu.takeout.merchant.dto;

import com.baixiagu.takeout.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdminReviewQuery extends PageQuery {

    /** ALL（默认）/ UNREPLIED / REPLIED */
    private String filter;

    /** 1–5，不传为全部 */
    private Integer rating;
}
