package org.wpy.service;

import org.wpy.dto.BannerDTO;
import org.wpy.entity.Banner;

import java.util.List;

public interface BannerService {

    List<Banner> listAll();

    /** 前台：启用的轮播图 */
    List<Banner> listEnabled();

    Banner create(BannerDTO dto);

    Banner update(BannerDTO dto);

    void delete(Long id);
}
