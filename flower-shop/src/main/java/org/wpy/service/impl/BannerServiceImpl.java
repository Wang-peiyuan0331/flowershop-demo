package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.wpy.dto.BannerDTO;
import org.wpy.entity.Banner;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.BannerMapper;
import org.wpy.service.BannerService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;

    @Override
    public List<Banner> listAll() {
        // sort 越小越靠前，因此与前台排序一致：sort 升序，同 sort 按 id 升序
        return bannerMapper.selectList(Wrappers.<Banner>lambdaQuery()
                .orderByAsc(Banner::getSort)
                .orderByAsc(Banner::getId));
    }

    @Override
    public List<Banner> listEnabled() {
        return bannerMapper.selectList(Wrappers.<Banner>lambdaQuery()
                .eq(Banner::getStatus, 1)
                .orderByAsc(Banner::getSort)
                .orderByAsc(Banner::getId));
    }

    @Override
    public Banner create(BannerDTO dto) {
        Banner banner = new Banner();
        banner.setTitle(trimToNull(dto.getTitle()));
        banner.setImage(dto.getImage());
        banner.setLink(trimToNull(dto.getLink()));
        banner.setSort(dto.getSort() == null ? 0 : dto.getSort());
        banner.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        banner.setIsDeleted(0);
        bannerMapper.insert(banner);
        return banner;
    }

    @Override
    public Banner update(BannerDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("轮播图 id 不能为空");
        }
        Banner exist = bannerMapper.selectById(dto.getId());
        if (exist == null) {
            throw BusinessException.badRequest("轮播图不存在");
        }
        exist.setTitle(trimToNull(dto.getTitle()));
        exist.setImage(dto.getImage());
        exist.setLink(trimToNull(dto.getLink()));
        if (dto.getSort() != null) {
            exist.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            exist.setStatus(dto.getStatus());
        }
        bannerMapper.updateById(exist);
        return exist;
    }

    @Override
    public void delete(Long id) {
        if (bannerMapper.selectById(id) == null) {
            throw BusinessException.badRequest("轮播图不存在");
        }
        bannerMapper.deleteById(id);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
