package org.wpy.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.wpy.exception.BusinessException;
import org.wpy.service.FileStorageService;
import org.wpy.vo.UploadVO;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final List<String> ALLOWED_EXT = List.of("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_SIZE = 10 * 1024 * 1024L;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Value("${app.upload.url-prefix:/api/upload}")
    private String urlPrefix;

    @Override
    public UploadVO storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("上传文件不能为空");
        }
        if (file.getSize() > MAX_SIZE) {
            throw BusinessException.badRequest("图片不能超过 10MB");
        }
        // 有些客户端（脚本、部分浏览器）不设置 content-type 或统一发 octet-stream，
        // 此时以扩展名白名单为准；只有当客户端明确声明了非图片类型时才拒绝
        String contentType = file.getContentType();
        boolean typeUnknown = contentType == null || contentType.isBlank()
                || "application/octet-stream".equalsIgnoreCase(contentType.split(";")[0].trim());
        if (!typeUnknown && !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw BusinessException.badRequest("只允许上传图片文件");
        }

        String ext = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXT.contains(ext)) {
            throw BusinessException.badRequest("仅支持 jpg/jpeg/png/gif/webp 格式");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(root);
            Path target = root.resolve(fileName).normalize();
            if (!target.startsWith(root)) {
                throw BusinessException.badRequest("非法的文件名");
            }
            file.transferTo(target.toFile());
            log.info("图片上传成功：{}", target);
        } catch (IOException e) {
            log.error("图片保存失败", e);
            throw new BusinessException(500, "图片保存失败，请重试");
        }

        return UploadVO.builder()
                .url(urlPrefix + "/" + fileName)
                .fileName(fileName)
                .build();
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw BusinessException.badRequest("文件缺少扩展名");
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
