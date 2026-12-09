package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wpy.constant.RoleEnum;
import org.wpy.dto.ProductSkuDTO;
import org.wpy.dto.ProductSpuDTO;
import org.wpy.entity.Category;
import org.wpy.entity.Merchant;
import org.wpy.entity.ProductSku;
import org.wpy.entity.ProductSpu;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.CategoryMapper;
import org.wpy.mapper.MerchantMapper;
import org.wpy.mapper.ProductSkuMapper;
import org.wpy.mapper.ProductSpuMapper;
import org.wpy.mapper.ReviewMapper;
import org.wpy.service.ProductService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.ProductDetailVO;
import org.wpy.vo.ProductSkuVO;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Integer STATUS_ON_SALE = 1;

    private final ProductSpuMapper spuMapper;
    private final ProductSkuMapper skuMapper;
    private final CategoryMapper categoryMapper;
    private final MerchantMapper merchantMapper;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductDetailVO createByMerchant(ProductSpuDTO dto) {
        Long merchantId = SecurityUtils.currentMerchantId();
        Category category = requireCategory(dto.getCategoryId());

        ProductSpu spu = new ProductSpu();
        spu.setMerchantId(merchantId);
        spu.setCategoryId(category.getId());
        spu.setName(dto.getName().trim());
        spu.setMainImage(dto.getMainImage());
        spu.setImages(dto.getImages());
        spu.setDescription(dto.getDescription());
        spu.setStatus(dto.getStatus() == null ? STATUS_ON_SALE : dto.getStatus());
        spuMapper.insert(spu);

        for (ProductSkuDTO skuDTO : dto.getSkus()) {
            ProductSku sku = new ProductSku();
            sku.setSpuId(spu.getId());
            sku.setSpecName(skuDTO.getSpecName().trim());
            sku.setPrice(skuDTO.getPrice());
            sku.setStock(skuDTO.getStock());
            sku.setImage(skuDTO.getImage());
            skuMapper.insert(sku);
        }

        log.info("商家 {} 新增商品：{}（{} 个规格）", merchantId, spu.getName(), dto.getSkus().size());
        return buildDetail(spu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductDetailVO updateByMerchant(ProductSpuDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("商品 id 不能为空");
        }
        Long merchantId = SecurityUtils.currentMerchantId();
        ProductSpu spu = requireOwnSpu(dto.getId(), merchantId);
        Category category = requireCategory(dto.getCategoryId());

        spu.setCategoryId(category.getId());
        spu.setName(dto.getName().trim());
        spu.setMainImage(dto.getMainImage());
        spu.setImages(dto.getImages());
        spu.setDescription(dto.getDescription());
        if (dto.getStatus() != null) {
            spu.setStatus(dto.getStatus());
        }
        spuMapper.updateById(spu);

        syncSkus(spu.getId(), dto.getSkus());
        return buildDetail(spu);
    }

    @Override
    public IPage<ProductSpu> pageByMerchant(int page, int size, String keyword, Integer status) {
        Long merchantId = SecurityUtils.currentMerchantId();
        IPage<ProductSpu> p = new Page<>(page, size);
        return spuMapper.selectPageByMerchant(p, merchantId, trimToNull(keyword), status);
    }

    @Override
    public ProductDetailVO detailForMerchant(Long id) {
        ProductSpu spu = requireOwnSpu(id, SecurityUtils.currentMerchantId());
        return buildDetail(spu);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != STATUS_ON_SALE)) {
            throw BusinessException.badRequest("商品状态只能是 0（下架）或 1（上架）");
        }
        ProductSpu spu = requireOwnSpu(id, SecurityUtils.currentMerchantId());
        spu.setStatus(status);
        spuMapper.updateById(spu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByMerchant(Long id) {
        ProductSpu spu = requireOwnSpu(id, SecurityUtils.currentMerchantId());
        spuMapper.deleteById(spu.getId());
        skuMapper.delete(Wrappers.<ProductSku>lambdaQuery().eq(ProductSku::getSpuId, spu.getId()));
    }

    @Override
    public IPage<ProductSpu> pageOnSale(int page, int size, Long categoryId, Long merchantId, String keyword,
                                        BigDecimal minPrice, BigDecimal maxPrice, String sort) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw BusinessException.badRequest("价格区间不正确：最低价不能大于最高价");
        }
        if (minPrice != null && minPrice.signum() < 0) {
            throw BusinessException.badRequest("最低价不能为负数");
        }
        String sortParam = switch (sort == null ? "" : sort.trim()) {
            case "price_asc", "price_desc" -> sort.trim();
            default -> null;
        };
        return spuMapper.selectPageOnSale(new Page<>(page, size), categoryId, merchantId, trimToNull(keyword),
                minPrice, maxPrice, sortParam);
    }

    @Override
    public ProductDetailVO detailPublic(Long id) {
        ProductSpu spu = spuMapper.selectById(id);
        if (spu == null || !STATUS_ON_SALE.equals(spu.getStatus())) {
            throw BusinessException.badRequest("商品不存在或已下架");
        }
        return buildDetail(spu);
    }

    @Override
    public IPage<ProductSpu> pageAllForAdmin(int page, int size, Long merchantId, String keyword, Integer status) {
        return spuMapper.selectPageForAdmin(new Page<>(page, size), merchantId, trimToNull(keyword), status);
    }

    // ================= 内部方法 =================

    /** 校验并返回自己店铺的商品，防止商家操作他人商品 */
    private ProductSpu requireOwnSpu(Long id, Long merchantId) {
        ProductSpu spu = spuMapper.selectById(id);
        if (spu == null) {
            throw BusinessException.badRequest("商品不存在");
        }
        if (!Objects.equals(spu.getMerchantId(), merchantId)) {
            throw BusinessException.forbidden("无权操作其他商家的商品");
        }
        return spu;
    }

    private Category requireCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw BusinessException.badRequest("商品分类不存在");
        }
        if (!Objects.equals(category.getStatus(), 1)) {
            throw BusinessException.badRequest("该分类已停用，无法关联商品");
        }
        return category;
    }

    /**
     * SKU 增量同步：
     * - 传了 id 的：更新
     * - 没传 id 的：新增
     * - 原库有、本次未提交的：逻辑删除
     */
    private void syncSkus(Long spuId, List<ProductSkuDTO> skuDTOs) {
        List<ProductSku> existList = skuMapper.selectBySpuId(spuId);
        Map<Long, ProductSku> existMap = existList.stream()
                .collect(Collectors.toMap(ProductSku::getId, Function.identity()));

        Set<Long> submittedIds = new HashSet<>();
        for (ProductSkuDTO dto : skuDTOs) {
            if (dto.getId() != null) {
                ProductSku exist = existMap.get(dto.getId());
                if (exist == null) {
                    throw BusinessException.badRequest("规格不存在或不属于当前商品：" + dto.getId());
                }
                exist.setSpecName(dto.getSpecName().trim());
                exist.setPrice(dto.getPrice());
                exist.setStock(dto.getStock());
                exist.setImage(dto.getImage());
                skuMapper.updateById(exist);
                submittedIds.add(dto.getId());
            } else {
                ProductSku sku = new ProductSku();
                sku.setSpuId(spuId);
                sku.setSpecName(dto.getSpecName().trim());
                sku.setPrice(dto.getPrice());
                sku.setStock(dto.getStock());
                sku.setImage(dto.getImage());
                skuMapper.insert(sku);
            }
        }

        List<Long> toDelete = existMap.keySet().stream()
                .filter(sid -> !submittedIds.contains(sid))
                .toList();
        if (!toDelete.isEmpty()) {
            skuMapper.deleteByIds(toDelete);
        }
    }

    private ProductDetailVO buildDetail(ProductSpu spu) {
        ProductDetailVO vo = new ProductDetailVO();
        vo.setId(spu.getId());
        vo.setMerchantId(spu.getMerchantId());
        vo.setCategoryId(spu.getCategoryId());
        vo.setName(spu.getName());
        vo.setMainImage(spu.getMainImage());
        vo.setDescription(spu.getDescription());
        vo.setStatus(spu.getStatus());
        vo.setCreateTime(spu.getCreateTime());
        vo.setImages(splitImages(spu.getImages()));

        Merchant merchant = merchantMapper.selectById(spu.getMerchantId());
        if (merchant != null) {
            vo.setShopName(merchant.getShopName());
        }
        Category category = categoryMapper.selectById(spu.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        List<ProductSku> skus = skuMapper.selectBySpuId(spu.getId());
        List<ProductSkuVO> skuVOs = skus.stream().map(s -> {
            ProductSkuVO sv = new ProductSkuVO();
            sv.setId(s.getId());
            sv.setSpecName(s.getSpecName());
            sv.setPrice(s.getPrice());
            sv.setStock(s.getStock());
            sv.setImage(s.getImage());
            return sv;
        }).toList();
        vo.setSkus(skuVOs);

        if (!skuVOs.isEmpty()) {
            vo.setMinPrice(skuVOs.stream().map(ProductSkuVO::getPrice).min(BigDecimal::compareTo).orElse(null));
            vo.setMaxPrice(skuVOs.stream().map(ProductSkuVO::getPrice).max(BigDecimal::compareTo).orElse(null));
        }

        // 评价汇总：数量 + 平均分（详情页直接展示，前端不必再请求一次）
        Long reviewCount = reviewMapper.countBySpu(spu.getId());
        vo.setReviewCount(reviewCount == null ? 0L : reviewCount);
        BigDecimal avgRating = reviewMapper.avgRatingBySpu(spu.getId());
        vo.setAvgRating(avgRating == null ? BigDecimal.ZERO
                : avgRating.setScale(2, java.math.RoundingMode.HALF_UP));
        return vo;
    }

    private List<String> splitImages(String images) {
        if (images == null || images.isBlank()) {
            return List.of();
        }
        return Arrays.stream(images.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
