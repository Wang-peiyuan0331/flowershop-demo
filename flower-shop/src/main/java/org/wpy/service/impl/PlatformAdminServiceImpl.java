package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.wpy.constant.OrderStatusEnum;
import org.wpy.constant.RoleEnum;
import org.wpy.entity.Merchant;
import org.wpy.entity.Order;
import org.wpy.entity.ProductSpu;
import org.wpy.entity.User;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.*;
import org.wpy.service.PlatformAdminService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.AdminDashboardVO;
import org.wpy.vo.CategoryStatVO;
import org.wpy.vo.DailyTrendVO;
import org.wpy.vo.MerchantAdminVO;
import org.wpy.vo.MerchantDashboardVO;
import org.wpy.vo.MerchantSalesVO;
import org.wpy.vo.PriceBandVO;
import org.wpy.vo.UserAdminVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlatformAdminServiceImpl implements PlatformAdminService {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final ProductSpuMapper spuMapper;
    private final CategoryMapper categoryMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    public IPage<UserAdminVO> pageUsers(int page, int size, String keyword, String role, Integer status) {
        IPage<User> userPage = userMapper.selectPage(new Page<>(page, size),
                Wrappers.<User>lambdaQuery()
                        .and(keyword != null && !keyword.isBlank(), w -> w
                                .like(User::getUsername, keyword)
                                .or()
                                .like(User::getNickname, keyword))
                        .eq(role != null && !role.isBlank(), User::getRole, role)
                        .eq(status != null, User::getStatus, status)
                        .orderByDesc(User::getCreateTime));
        return userPage.convert(this::toUserVO);
    }

    @Override
    public void changeUserStatus(Long userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw BusinessException.badRequest("状态只能是 0（禁用）或 1（启用）");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.badRequest("用户不存在");
        }
        if (RoleEnum.ADMIN.getCode().equals(user.getRole())) {
            throw BusinessException.badRequest("不能禁用平台管理员账号");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public IPage<MerchantAdminVO> pageMerchants(int page, int size, String keyword, Integer status) {
        return merchantMapper.selectPageForAdmin(new Page<>(page, size),
                (keyword == null || keyword.isBlank()) ? null : keyword.trim(), status);
    }

    @Override
    public void changeMerchantStatus(Long merchantId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw BusinessException.badRequest("状态只能是 0（停用）或 1（启用）");
        }
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw BusinessException.badRequest("商家不存在");
        }
        merchant.setStatus(status);
        merchantMapper.updateById(merchant);
    }

    @Override
    public AdminDashboardVO adminDashboard() {
        AdminDashboardVO vo = new AdminDashboardVO();
        vo.setUserCount(userMapper.selectCount(null));
        vo.setCustomerCount(userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getRole, RoleEnum.CUSTOMER.getCode())));
        vo.setMerchantCount(userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getRole, RoleEnum.MERCHANT.getCode())));
        vo.setProductCount(spuMapper.selectCount(null));
        vo.setOrderCount(orderMapper.selectCount(null));
        vo.setTodayOrderCount(orderMapper.countToday());

        BigDecimal sales = orderMapper.sumSales();
        vo.setTotalSales(sales == null ? BigDecimal.ZERO : sales);

        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (OrderStatusEnum status : OrderStatusEnum.values()) {
            Long count = orderMapper.countByStatus(status.getCode());
            statusCounts.put(status.getCode(), count == null ? 0L : count);
        }
        vo.setStatusCounts(statusCounts);

        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        List<DailyTrendVO> rawTrend = orderMapper.selectDailyTrend(start, today);
        Map<String, DailyTrendVO> trendByDate = new HashMap<>();
        if (rawTrend != null) {
            rawTrend.forEach(item -> trendByDate.put(item.getDate(), item));
        }
        List<DailyTrendVO> dailyTrend = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate date = start.plusDays(i);
            DailyTrendVO item = trendByDate.get(date.toString());
            if (item == null) {
                item = new DailyTrendVO();
                item.setDate(date.toString());
                item.setOrderCount(0L);
                item.setSalesAmount(BigDecimal.ZERO);
            }
            dailyTrend.add(item);
        }
        vo.setDailyTrend(dailyTrend);

        vo.setCategoryStats(categoryMapper.selectProductStats());
        vo.setMerchantSales(orderItemMapper.selectTopMerchants());

        Map<String, Long> bandCounts = new HashMap<>();
        List<PriceBandVO> rawBands = spuMapper.selectPriceBandStats();
        if (rawBands != null) {
            rawBands.forEach(item -> bandCounts.put(item.getName(), item.getProductCount()));
        }
        List<PriceBandVO> priceBands = new ArrayList<>(4);
        for (String band : List.of("99元以下", "100-199元", "200-299元", "300元以上")) {
            PriceBandVO item = new PriceBandVO();
            item.setName(band);
            item.setProductCount(bandCounts.getOrDefault(band, 0L));
            priceBands.add(item);
        }
        vo.setPriceBands(priceBands);
        return vo;
    }

    @Override
    public MerchantDashboardVO merchantDashboard() {
        Long merchantId = SecurityUtils.currentMerchantId();
        Merchant merchant = merchantMapper.selectById(merchantId);

        MerchantDashboardVO vo = new MerchantDashboardVO();
        vo.setShopName(merchant == null ? null : merchant.getShopName());
        vo.setProductCount(defaultZero(spuMapper.countByMerchant(merchantId)));
        vo.setOnSaleProductCount(defaultZero(spuMapper.countByMerchantAndStatus(merchantId, 1)));
        vo.setOrderCount(defaultZero(orderMapper.countByMerchant(merchantId)));
        vo.setPendingShipCount(defaultZero(orderMapper.countByMerchantAndStatus(
                merchantId, OrderStatusEnum.PAID.getCode())));

        BigDecimal sales = orderItemMapper.sumSalesByMerchant(merchantId);
        vo.setTotalSales(sales == null ? BigDecimal.ZERO : sales);
        return vo;
    }

    private UserAdminVO toUserVO(User user) {
        UserAdminVO vo = new UserAdminVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    private Long defaultZero(Long value) {
        return value == null ? 0L : value;
    }
}
