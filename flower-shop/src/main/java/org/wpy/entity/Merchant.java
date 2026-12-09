package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商家店铺信息：与 user 一对一（user.role = MERCHANT 时才有记录）
 */
@Data
@TableName("merchant")
@Schema(description = "商家店铺")
public class Merchant implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "店铺 ID")
    private Long id;

    /** 关联用户 id，唯一 */
    @Schema(description = "关联用户 ID（唯一）")
    private Long userId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺 Logo 地址")
    private String shopLogo;

    @Schema(description = "店铺简介")
    private String shopDesc;

    /** 店铺状态：0 停用，1 正常 */
    @Schema(description = "店铺状态：0 停用，1 正常")
    private Integer status;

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
