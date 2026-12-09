package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "轮播图新增 / 修改入参")
public class BannerDTO {

    @Schema(description = "轮播图 ID（编辑时必传）")
    private Long id;

    @Size(max = 100, message = "轮播标题不能超过 100 字")
    @Schema(description = "轮播标题（展示在图片上，可为空）", example = "挚爱红玫瑰 · 情人节限定")
    private String title;

    @NotBlank(message = "轮播图片不能为空")
    @Schema(description = "图片地址", example = "/api/upload/xxx.jpg")
    private String image;

    @Schema(description = "跳转链接：纯数字视为商品 ID，/ 开头视为站内路径，其余按外链处理")
    private String link;

    @Schema(description = "排序值，越小越靠前", example = "10")
    private Integer sort;

    /** 0 停用，1 启用 */
    @Schema(description = "状态：1 启用，0 停用", example = "1")
    private Integer status;
}
