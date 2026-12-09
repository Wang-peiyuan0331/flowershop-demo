package org.wpy.vo;

import lombok.Builder;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商家店铺资料（商家端「店铺设置」页）
 */
@Data
@Builder
@Schema(description = "商家店铺资料")
public class ShopProfileVO {

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "账号昵称")
    private String nickname;

    @Schema(description = "账号头像")
    private String avatar;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺 Logo")
    private String shopLogo;

    @Schema(description = "店铺简介")
    private String shopDesc;

    /** 店铺状态：0 停用 / 1 启用 */
    @Schema(description = "店铺状态：1 营业中，0 停业")
    private Integer status;
}
