package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "收藏列表项")
public class FavoriteItemVO {

    /** 收藏记录 id */
    @Schema(description = "收藏记录 ID")
    private Long id;

    @Schema(description = "商品 ID")
    private Long spuId;

    @Schema(description = "商品名称")
    private String spuName;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "商品状态：1 上架，0 下架")
    private Integer spuStatus;

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "最低规格价（元）")
    private BigDecimal minPrice;

    @Schema(description = "收藏时间")
    private LocalDateTime createTime;
}
