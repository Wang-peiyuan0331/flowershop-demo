package org.wpy.vo;

import lombok.Data;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "管理端商家列表项")
public class MerchantAdminVO {

    @Schema(description = "商家（店铺）ID")
    private Long id;

    @Schema(description = "账号用户 ID")
    private Long userId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺 Logo")
    private String shopLogo;

    @Schema(description = "店铺状态：1 启用，0 停用")
    private Integer status;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "入驻时间")
    private LocalDateTime createTime;
}
