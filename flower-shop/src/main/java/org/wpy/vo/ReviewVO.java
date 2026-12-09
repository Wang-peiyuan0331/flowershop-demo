package org.wpy.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/** 评价展示对象（顾客我的评价 / 商品评价 / 商家后台 / 平台后台共用） */
@Data
@Schema(description = "评价详情（含商品与店铺信息）")
public class ReviewVO {

    @Schema(description = "评价 ID")
    private Long id;

    @Schema(description = "订单 ID")
    private Long orderId;

    @Schema(description = "订单明细 ID")
    private Long orderItemId;

    @Schema(description = "评价人用户 ID")
    private Long userId;

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "商品 ID")
    private Long spuId;

    @Schema(description = "规格 ID")
    private Long skuId;

    @Schema(description = "评分（1-5 星）")
    private Integer rating;

    @Schema(description = "评价内容")
    private String content;

    /** 数据库中的逗号分隔原值 */
    @Schema(description = "晒图，逗号分隔的 URL 字符串")
    private String images;

    /** 拆好的晒图列表，便于前端直接遍历 */
    @Schema(description = "晒图数组")
    private List<String> imageList;

    @Schema(description = "是否匿名：1 是，0 否")
    private Integer isAnonymous;

    @Schema(description = "商家回复内容")
    private String reply;

    @Schema(description = "回复时间")
    private LocalDateTime replyTime;

    @Schema(description = "评价时间")
    private LocalDateTime createTime;

    /** 商品名 */
    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品主图")
    private String mainImage;

    /** 规格名 */
    @Schema(description = "规格名称")
    private String specName;

    /** 评价人昵称（匿名时前端展示匿名，不返回昵称） */
    @Schema(description = "评价人昵称（匿名时前端展示「匿名用户」）")
    private String userNickname;

    /** 店铺名（商家/平台后台） */
    @Schema(description = "店铺名称")
    private String shopName;
}
