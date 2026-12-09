package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/** 商家回复评价（评价 id 走路径参数） */
@Data
@Schema(description = "商家回复评价入参")
public class ReviewReplyDTO {

    @NotBlank(message = "回复内容不能为空")
    @Size(max = 500, message = "回复最多 500 字")
    @Schema(description = "回复内容")
    private String reply;
}
