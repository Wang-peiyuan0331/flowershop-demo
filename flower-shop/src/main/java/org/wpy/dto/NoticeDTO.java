package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "公告新增 / 修改入参")
public class NoticeDTO {

    @Schema(description = "公告 ID（编辑时必传）")
    private Long id;

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 100, message = "公告标题不能超过 100 字")
    @Schema(description = "公告标题")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Schema(description = "公告正文")
    private String content;

    /** 0 下架，1 发布 */
    @Schema(description = "状态：1 发布，0 下架")
    private Integer status;
}
