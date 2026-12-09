package org.wpy.service;

import org.springframework.web.multipart.MultipartFile;
import org.wpy.vo.UploadVO;

public interface FileStorageService {

    /** 保存图片，返回可访问 URL */
    UploadVO storeImage(MultipartFile file);
}
