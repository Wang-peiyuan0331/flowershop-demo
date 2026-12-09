package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 收货地址簿（一名顾客可维护多条，最多 20 条）
 */
@Data
@TableName("address")
@Schema(description = "收货地址（顾客地址簿）")
public class Address implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "地址 ID")
    private Long id;

    @Schema(description = "所属顾客 ID")
    private Long userId;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "区 / 县")
    private String district;

    @Schema(description = "详细地址（街道、门牌号）")
    private String detailAddress;

    /** 是否默认：0 否，1 是（同一用户最多一条为 1） */
    @Schema(description = "是否默认地址：0 否，1 是（同一用户最多一条为 1）")
    private Integer isDefault;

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

    /** 拼成下单用的完整地址，省市区缺失时自动跳过 */
    public String fullAddress() {
        StringBuilder sb = new StringBuilder();
        if (province != null && !province.isBlank()) sb.append(province);
        if (city != null && !city.isBlank()) sb.append(city);
        if (district != null && !district.isBlank()) sb.append(district);
        sb.append(detailAddress == null ? "" : detailAddress);
        return sb.toString();
    }
}
