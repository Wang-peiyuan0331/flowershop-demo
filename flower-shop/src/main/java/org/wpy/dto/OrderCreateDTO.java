package org.wpy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 下单入参：支持两种商品来源
 * 1) cartIds：购物车结算（从购物车选中的行）
 * 2) items：立即购买（直接给 skuId + count）
 * 两者至少传一种，同时传时以 items 为准。
 * 跨商家商品会在服务层自动拆成多个订单。
 *
 * 收货信息支持两种来源：
 * - addressId：从地址簿选择（推荐，自动补全收货人/电话/地址）
 * - receiverName + receiverPhone + receiverAddress：手填
 * 传了 addressId 时以地址簿为准。
 */
@Data
@Schema(description = "创建订单入参：购物车结算或立即购买，跨店自动拆单")
public class OrderCreateDTO {

    @Schema(description = "购物车行 ID 集合（购物车结算时传）")
    private List<Long> cartIds;

    @Valid
    @Schema(description = "立即购买的商品明细（与 cartIds 二选一，同时传以 items 为准）")
    private List<OrderItemDTO> items;

    /** 地址簿 id，优先于下面三个手填字段 */
    @Schema(description = "收货地址 ID（优先使用，自动补全收货信息）")
    private Long addressId;

    @Size(max = 50, message = "收货人姓名过长")
    @Schema(description = "收货人（手填地址时必填）")
    private String receiverName;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "收货电话格式不正确")
    @Schema(description = "收货人手机号（手填地址时必填）")
    private String receiverPhone;

    @Size(max = 255, message = "收货地址过长")
    @Schema(description = "收货地址（手填地址时必填）")
    private String receiverAddress;
}
