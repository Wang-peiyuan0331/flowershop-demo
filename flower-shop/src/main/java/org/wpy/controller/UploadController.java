package org.wpy.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.wpy.service.FileStorageService;
import org.wpy.util.Result;
import org.wpy.vo.UploadVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 文件上传（/api/upload/**），需登录后调用
 * 商品主图、店铺 logo、轮播图、用户头像统一走这里
 */
@Tag(name = "文件上传", description = "商品图、店铺 Logo、轮播图、用户头像通用上传")
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {

    private final FileStorageService fileStorageService;

    @Operation(summary = "上传图片，返回可访问 URL")
    @PostMapping("/image")
    public Result<UploadVO> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success("上传成功", fileStorageService.storeImage(file));
    }
}
