package org.wpy.vo;

import lombok.Data;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "前台店铺主页信息")
public class ShopDetailVO {

    @Schema(description = "店铺 ID（merchant.id）")
    private Long id;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺 Logo 地址")
    private String shopLogo;

    @Schema(description = "店铺简介")
    private String shopDesc;

    @Schema(description = "店铺状态：1 正常，0 停用")
    private Integer status;

    @Schema(description = "在售商品数")
    private Long onSaleCount;

    @Schema(description = "商品总数（含下架）")
    private Long totalCount;

    @Schema(description = "入驻时间")
    private LocalDateTime createTime;
}
