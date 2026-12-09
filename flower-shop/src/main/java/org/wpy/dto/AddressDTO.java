package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/** 新增/修改收货地址 */
@Data
@Schema(description = "收货地址新增 / 修改入参")
public class AddressDTO {

    @Schema(description = "地址 ID（编辑时必传）")
    private Long id;

    @NotBlank(message = "收货人不能为空")
    @Size(max = 30, message = "收货人姓名过长")
    @Schema(description = "收货人姓名")
    private String receiverName;

    @NotBlank(message = "收货电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收货电话格式不正确")
    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Size(max = 30, message = "省份过长")
    @Schema(description = "省")
    private String province;

    @Size(max = 30, message = "城市过长")
    @Schema(description = "市")
    private String city;

    @Size(max = 30, message = "区县过长")
    @Schema(description = "区 / 县")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    @Size(max = 150, message = "详细地址过长")
    @Schema(description = "详细地址（街道、门牌号）")
    private String detailAddress;

    /** 0/1，1 表示设为默认地址 */
    @Schema(description = "是否默认地址：1 是，0 否")
    private Integer isDefault;
}
