package org.wpy.vo;

import lombok.Data;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "我收藏的店铺")
public class ShopFavoriteVO {

    @Schema(description = "收藏记录 ID")
    private Long id;

    @Schema(description = "店铺 ID（下单页/店铺页跳转用）")
    private Long merchantId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺 Logo 地址")
    private String shopLogo;

    @Schema(description = "店铺简介")
    private String shopDesc;

    @Schema(description = "店铺状态：1 正常，0 停用")
    private Integer status;

    @Schema(description = "在售商品数")
    private Integer productCount;

    @Schema(description = "收藏时间")
    private LocalDateTime createTime;
}
