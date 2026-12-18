package com.baixiagu.takeout.cart.dto;

import lombok.Data;
import java.util.List;
import jakarta.validation.constraints.NotBlank;


@Data
public class SelectedOptionParam {
    @NotBlank(message = "groupId 不能为空")
    private String groupId;

    /** SINGLE 组必须恰好 1 个，MULTI 组可空 */
    private List<String> optionIds;
}
