package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商品 SKU：SPU 的具体规格（如「11 支装」「19 支装」），价格与库存的最终载体
 */
@Data
@TableName("product_sku")
@Schema(description = "商品规格（SKU）")
public class ProductSku implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "规格 ID")
    private Long id;

    @Schema(description = "所属商品 ID")
    private Long spuId;

    /** 规格名称，如「11 支 + 礼盒装」 */
    @Schema(description = "规格名称，如「11 支 + 礼盒装」")
    private String specName;

    /** 售价，统一用 BigDecimal，禁止 double */
    @Schema(description = "售价（元，BigDecimal）")
    private BigDecimal price;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "规格图片地址")
    private String image;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_deleted")
    @Schema(description = "逻辑删除标记：0 未删除，1 已删除（查询时自动过滤）")
    private Integer isDeleted;
}
