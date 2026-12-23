package com.anmo.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交评价请求。
 */
@Data
public class CreateReviewRequest {

    @NotNull(message = "星级不能为空")
    @Min(value = 1, message = "星级范围 1-5")
    @Max(value = 5, message = "星级范围 1-5")
    private Integer star;

    @Size(max = 512, message = "评价内容过长")
    private String content;
}
