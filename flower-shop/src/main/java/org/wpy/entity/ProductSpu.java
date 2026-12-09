package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商品 SPU：一款鲜花（如「红玫瑰」），归属某个商家
 * 具体规格、价格、库存在 product_sku
 */
@Data
@TableName("product_spu")
@Schema(description = "商品（SPU）")
public class ProductSpu implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "商品 ID")
    private Long id;

    /** 所属商家 id，商家后台数据隔离依据 */
    @Schema(description = "所属商家 ID（商家后台数据隔离依据）")
    private Long merchantId;

    @Schema(description = "分类 ID")
    private Long categoryId;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "主图地址")
    private String mainImage;

    /** 详情图，多张用英文逗号分隔 */
    @Schema(description = "详情图，多个用英文逗号分隔")
    private String images;

    @Schema(description = "商品描述")
    private String description;

    /** 上下架：0 下架，1 上架 */
    @Schema(description = "上下架：0 下架，1 上架")
    private Integer status;

    /** 列表页展示用的最低价（非数据库字段，由联表查询带出） */
    @TableField(exist = false)
    @Schema(description = "列表展示用最低价（非数据库字段，联表查询带出）")
    private java.math.BigDecimal minPrice;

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
