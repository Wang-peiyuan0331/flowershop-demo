package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商家店铺资料修改
 */
@Data
@Schema(description = "店铺资料修改入参")
public class ShopProfileDTO {

    @NotBlank(message = "店铺名称不能为空")
    @Size(max = 50, message = "店铺名称最多 50 个字符")
    @Schema(description = "店铺名称")
    private String shopName;

    @Size(max = 500, message = "店铺 Logo 地址过长")
    @Schema(description = "店铺 Logo 地址")
    private String shopLogo;

    @Size(max = 255, message = "店铺简介最多 255 个字符")
    @Schema(description = "店铺简介")
    private String shopDesc;
}
