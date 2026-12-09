package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.wpy.entity.OrderItem;
import org.wpy.vo.MerchantSalesVO;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    /** 按订单 id 查明细（订单详情页 / 后台订单详情） */
    @Select("SELECT * FROM order_item WHERE is_deleted = 0 AND order_id = #{orderId}")
    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 商家后台：只看自己店铺的订单明细，联表 order 取订单状态
     * 商家数据隔离的关键查询
     */
    @Select("""
            SELECT oi.* FROM order_item oi
            JOIN `order` o ON oi.order_id = o.id
            WHERE oi.is_deleted = 0 AND o.is_deleted = 0
              AND oi.merchant_id = #{merchantId}
              AND (#{status} IS NULL OR #{status} = '' OR o.status = #{status})
            ORDER BY oi.create_time DESC
            """)
    IPage<OrderItem> selectPageByMerchant(IPage<OrderItem> page,
                                          @Param("merchantId") Long merchantId,
                                          @Param("status") String status);

    /** 商家某状态待处理数量（看板用，如待发货） */
    @Select("""
            SELECT COUNT(*) FROM order_item oi
            JOIN `order` o ON oi.order_id = o.id
            WHERE oi.is_deleted = 0 AND o.is_deleted = 0
              AND oi.merchant_id = #{merchantId} AND o.status = #{status}
            """)
    Long countByMerchantAndStatus(@Param("merchantId") Long merchantId, @Param("status") String status);

    /** 商家销售额统计：只统计已支付及之后的状态（看板用） */
    @Select("""
            SELECT IFNULL(SUM(oi.sku_price * oi.count), 0) FROM order_item oi
            JOIN `order` o ON oi.order_id = o.id
            WHERE oi.is_deleted = 0 AND o.is_deleted = 0
              AND oi.merchant_id = #{merchantId}
              AND o.status IN ('PAID', 'SHIPPED', 'FINISHED')
            """)
    BigDecimal sumSalesByMerchant(@Param("merchantId") Long merchantId);

    /** 平台看板：商家成交额排行（列出全部店铺，未成交记为 0） */
    @Select("""
            SELECT m.id AS merchantId, m.shop_name AS shopName,
                   IFNULL(SUM(CASE WHEN o.status IN ('PAID', 'SHIPPED', 'FINISHED')
                                   THEN oi.sku_price * oi.count ELSE 0 END), 0) AS salesAmount,
                   COUNT(DISTINCT CASE WHEN o.status IN ('PAID', 'SHIPPED', 'FINISHED')
                                       THEN o.id END) AS orderCount
            FROM merchant m
            LEFT JOIN order_item oi ON oi.merchant_id = m.id AND oi.is_deleted = 0
            LEFT JOIN `order` o ON o.id = oi.order_id AND o.is_deleted = 0
            WHERE m.is_deleted = 0
            GROUP BY m.id, m.shop_name
            ORDER BY salesAmount DESC
            LIMIT 5
            """)
    List<MerchantSalesVO> selectTopMerchants();

    /**
     * 订单详情明细：带商品名称、主图、店铺名（下单快照的规格与单价以 order_item 为准）
     */
    @Select("""
            SELECT oi.id, oi.order_id, oi.spu_id, oi.sku_id,
                   oi.sku_spec_name AS spec_name, oi.sku_price AS price, oi.count,
                   p.name AS spu_name, p.main_image, oi.merchant_id, m.shop_name
            FROM order_item oi
            LEFT JOIN product_spu p ON p.id = oi.spu_id AND p.is_deleted = 0
            LEFT JOIN merchant m ON m.id = oi.merchant_id AND m.is_deleted = 0
            WHERE oi.is_deleted = 0 AND oi.order_id = #{orderId}
            """)
    List<org.wpy.vo.OrderItemVO> selectDetailByOrderId(@Param("orderId") Long orderId);

    /** 该订单是否包含指定商家的商品（商家操作订单前的归属校验） */
    @Select("""
            SELECT COUNT(*) FROM order_item
            WHERE is_deleted = 0 AND order_id = #{orderId} AND merchant_id = #{merchantId}
            """)
    Long countByOrderAndMerchant(@Param("orderId") Long orderId, @Param("merchantId") Long merchantId);
}
