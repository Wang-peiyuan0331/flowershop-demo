package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wpy.constant.OrderStatusEnum;
import org.wpy.dto.ReviewDTO;
import org.wpy.entity.Order;
import org.wpy.entity.OrderItem;
import org.wpy.entity.Review;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.OrderItemMapper;
import org.wpy.mapper.OrderMapper;
import org.wpy.mapper.ReviewMapper;
import org.wpy.service.ReviewService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.ReviewSummaryVO;
import org.wpy.vo.ReviewVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO create(ReviewDTO dto) {
        Long userId = SecurityUtils.currentUserId();

        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw BusinessException.badRequest("订单不存在");
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw BusinessException.forbidden("无权评价他人的订单");
        }
        if (!OrderStatusEnum.FINISHED.getCode().equals(order.getStatus())) {
            throw BusinessException.badRequest("订单完成后才能评价");
        }

        OrderItem item = orderItemMapper.selectById(dto.getOrderItemId());
        if (item == null || !Objects.equals(item.getOrderId(), order.getId())) {
            throw BusinessException.badRequest("订单明细不存在或不属于该订单");
        }

        Review payload = new Review();
        payload.setOrderId(order.getId());
        payload.setOrderItemId(item.getId());
        payload.setUserId(userId);
        payload.setMerchantId(item.getMerchantId());
        payload.setSpuId(item.getSpuId());
        payload.setSkuId(item.getSkuId());
        payload.setRating(dto.getRating());
        payload.setContent(trimToNull(dto.getContent()));
        payload.setImages(trimToNull(dto.getImages()));
        payload.setIsAnonymous(dto.getIsAnonymous() != null && dto.getIsAnonymous() == 1 ? 1 : 0);

        Review existing = reviewMapper.selectRawByOrderItem(item.getId());
        if (existing != null) {
            if (existing.getIsDeleted() != null && existing.getIsDeleted() == 0) {
                throw BusinessException.badRequest("该商品已评价，不能重复评价");
            }
            // 之前删过评价：复用旧行（uk_order_item 唯一索引不允许插入新行）
            payload.setId(existing.getId());
            reviewMapper.restore(payload);
        } else {
            reviewMapper.insert(payload);
        }

        log.info("顾客 {} 评价订单 {} 明细 {}：{} 星", userId, order.getId(), item.getId(), dto.getRating());
        ReviewVO vo = reviewMapper.selectVoById(payload.getId());
        fillDerived(vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMine(Long id) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw BusinessException.badRequest("评价不存在");
        }
        if (!Objects.equals(review.getUserId(), SecurityUtils.currentUserId())) {
            throw BusinessException.forbidden("无权删除他人的评价");
        }
        reviewMapper.deleteById(id);
    }

    @Override
    public IPage<ReviewVO> pageMine(int page, int size) {
        IPage<ReviewVO> result = reviewMapper.selectPageByUser(new Page<>(page, size), SecurityUtils.currentUserId());
        result.getRecords().forEach(this::fillDerived);
        return result;
    }

    @Override
    public IPage<ReviewVO> pageBySpu(Long spuId, int page, int size) {
        IPage<ReviewVO> result = reviewMapper.selectPageBySpu(new Page<>(page, size), spuId);
        result.getRecords().forEach(this::fillDerived);
        return result;
    }

    @Override
    public ReviewSummaryVO summary(Long spuId) {
        ReviewSummaryVO vo = new ReviewSummaryVO();
        vo.setSpuId(spuId);

        Long count = reviewMapper.countBySpu(spuId);
        count = count == null ? 0L : count;
        vo.setReviewCount(count);

        BigDecimal avg = reviewMapper.avgRatingBySpu(spuId);
        vo.setAvgRating(avg == null ? BigDecimal.ZERO : avg.setScale(2, RoundingMode.HALF_UP));

        Map<Integer, Long> dist = new LinkedHashMap<>();
        for (int i = 5; i >= 1; i--) {
            dist.put(i, 0L);
        }
        for (Map<String, Object> row : reviewMapper.ratingDistribution(spuId)) {
            Object rating = row.get("rating");
            Object cnt = row.get("cnt");
            if (rating instanceof Number r && cnt instanceof Number c) {
                dist.put(r.intValue(), c.longValue());
            }
        }
        vo.setRatingDist(dist);

        long good = dist.getOrDefault(5, 0L) + dist.getOrDefault(4, 0L);
        vo.setGoodRate(count == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(good).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
        return vo;
    }

    @Override
    public IPage<ReviewVO> pageByMerchant(int page, int size, Integer replyStatus) {
        IPage<ReviewVO> result = reviewMapper.selectPageByMerchant(new Page<>(page, size),
                SecurityUtils.currentMerchantId(), replyStatus);
        result.getRecords().forEach(this::fillDerived);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(Long id, String reply) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw BusinessException.badRequest("评价不存在");
        }
        if (!Objects.equals(review.getMerchantId(), SecurityUtils.currentMerchantId())) {
            throw BusinessException.forbidden("只能回复本店商品的评价");
        }
        review.setReply(reply.trim());
        review.setReplyTime(LocalDateTime.now());
        reviewMapper.updateById(review);
    }

    @Override
    public IPage<ReviewVO> pageForAdmin(int page, int size, String keyword, Integer rating) {
        IPage<ReviewVO> result = reviewMapper.selectPageForAdmin(new Page<>(page, size),
                (keyword == null || keyword.isBlank()) ? null : keyword.trim(), rating);
        result.getRecords().forEach(this::fillDerived);
        return result;
    }

    @Override
    public ReviewVO toVO(Review review) {
        if (review == null) {
            return null;
        }
        ReviewVO vo = new ReviewVO();
        vo.setId(review.getId());
        vo.setOrderId(review.getOrderId());
        vo.setOrderItemId(review.getOrderItemId());
        vo.setUserId(review.getUserId());
        vo.setMerchantId(review.getMerchantId());
        vo.setSpuId(review.getSpuId());
        vo.setSkuId(review.getSkuId());
        vo.setRating(review.getRating());
        vo.setContent(review.getContent());
        vo.setImages(review.getImages());
        vo.setIsAnonymous(review.getIsAnonymous());
        vo.setReply(review.getReply());
        vo.setReplyTime(review.getReplyTime());
        vo.setCreateTime(review.getCreateTime());
        fillDerived(vo);
        return vo;
    }

    // ================= 内部方法 =================

    /** 关联字段的二次加工：晒图拆列表、匿名评价隐藏昵称 */
    private void fillDerived(ReviewVO vo) {
        vo.setImageList(splitImages(vo.getImages()));
        if (vo.getIsAnonymous() != null && vo.getIsAnonymous() == 1) {
            vo.setUserNickname(null);
        }
    }

    private List<String> splitImages(String images) {
        if (images == null || images.isBlank()) {
            return List.of();
        }
        return Arrays.stream(images.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
