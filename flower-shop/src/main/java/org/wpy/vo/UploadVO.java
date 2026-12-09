package org.wpy.vo;

import lombok.Builder;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@Schema(description = "图片上传结果")
public class UploadVO {

    /** 可直接给前端 <img src> 使用的相对地址，如 /api/upload/xxx.jpg */
    @Schema(description = "可访问的图片地址，如 /api/upload/xxx.png")
    private String url;

    @Schema(description = "服务端保存的文件名")
    private String fileName;
}
