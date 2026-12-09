package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.wpy.entity.Order;
import org.wpy.vo.DailyTrendVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 顾客：我的订单分页（可选状态筛选） */
    @Select("""
            SELECT * FROM `order`
            WHERE is_deleted = 0 AND user_id = #{userId}
              AND (#{status} IS NULL OR #{status} = '' OR status = #{status})
            ORDER BY create_time DESC
            """)
    IPage<Order> selectPageByUser(IPage<Order> page,
                                  @Param("userId") Long userId,
                                  @Param("status") String status);

    /** 管理员：全量订单分页（按状态、订单号筛选） */
    @Select("""
            SELECT * FROM `order`
            WHERE is_deleted = 0
              AND (#{status} IS NULL OR #{status} = '' OR status = #{status})
              AND (#{orderNo} IS NULL OR #{orderNo} = '' OR order_no = #{orderNo})
            ORDER BY create_time DESC
            """)
    IPage<Order> selectPageAll(IPage<Order> page,
                               @Param("status") String status,
                               @Param("orderNo") String orderNo);

    /** 按状态统计订单数（看板用） */
    @Select("SELECT COUNT(*) FROM `order` WHERE is_deleted = 0 AND status = #{status}")
    Long countByStatus(@Param("status") String status);

    /**
     * 商家：本店订单分页。
     * 下单时按商家拆单，一个订单只属于一个商家，这里通过 order_item.merchant_id 反查
     */
    @Select("""
            SELECT o.* FROM `order` o
            JOIN order_item oi ON oi.order_id = o.id AND oi.is_deleted = 0
            WHERE o.is_deleted = 0 AND oi.merchant_id = #{merchantId}
              AND (#{status} IS NULL OR #{status} = '' OR o.status = #{status})
            GROUP BY o.id
            ORDER BY o.create_time DESC
            """)
    IPage<Order> selectPageByMerchant(IPage<Order> page,
                                      @Param("merchantId") Long merchantId,
                                      @Param("status") String status);

    /** 管理员看板：今日订单数 */
    @Select("SELECT COUNT(*) FROM `order` WHERE is_deleted = 0 AND DATE(create_time) = CURDATE()")
    Long countToday();

    /** 平台总销售额：只统计已支付及之后的状态 */
    @Select("SELECT IFNULL(SUM(total_amount), 0) FROM `order` WHERE is_deleted = 0 AND status IN ('PAID', 'SHIPPED', 'FINISHED')")
    BigDecimal sumSales();

    /** 平台看板：按天汇总订单量与成交额（成交额只计已支付及之后状态） */
    @Select("""
            SELECT DATE_FORMAT(create_time, '%Y-%m-%d') AS date,
                   COUNT(*) AS orderCount,
                   IFNULL(SUM(CASE WHEN status IN ('PAID', 'SHIPPED', 'FINISHED')
                                   THEN total_amount ELSE 0 END), 0) AS salesAmount
            FROM `order`
            WHERE is_deleted = 0
              AND create_time >= #{start}
              AND create_time < DATE_ADD(#{end}, INTERVAL 1 DAY)
            GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d')
            ORDER BY date ASC
            """)
    List<DailyTrendVO> selectDailyTrend(@Param("start") LocalDate start,
                                        @Param("end") LocalDate end);

    /** 商家看板：本店订单总数（按订单去重） */
    @Select("""
            SELECT COUNT(DISTINCT o.id) FROM `order` o
            JOIN order_item oi ON oi.order_id = o.id AND oi.is_deleted = 0
            WHERE o.is_deleted = 0 AND oi.merchant_id = #{merchantId}
            """)
    Long countByMerchant(@Param("merchantId") Long merchantId);

    /** 商家看板：本店某状态订单数 */
    @Select("""
            SELECT COUNT(DISTINCT o.id) FROM `order` o
            JOIN order_item oi ON oi.order_id = o.id AND oi.is_deleted = 0
            WHERE o.is_deleted = 0 AND oi.merchant_id = #{merchantId} AND o.status = #{status}
            """)
    Long countByMerchantAndStatus(@Param("merchantId") Long merchantId, @Param("status") String status);

    /** 管理员订单导出：不分页取全量（条件与列表页一致） */
    @Select("""
            <script>
            SELECT * FROM `order`
            WHERE is_deleted = 0
              <if test="status != null and status != ''"> AND status = #{status} </if>
              <if test="orderNo != null and orderNo != ''"> AND order_no = #{orderNo} </if>
            ORDER BY create_time DESC
            </script>
            """)
    List<Order> selectListForExport(@Param("status") String status, @Param("orderNo") String orderNo);

    /**
     * 商家订单导出：按明细行拍平，包含本店商品与收货信息。
     * 导出属于只读操作，数据量大时也是一次性流式写出，不做分页
     */
    @Select("""
            <script>
            SELECT o.order_no,
                   DATE_FORMAT(o.create_time, '%Y-%m-%d %H:%i:%s') AS create_time,
                   o.status AS status_desc,
                   p.name AS spu_name, oi.sku_spec_name AS spec_name,
                   oi.sku_price AS price, oi.count, (oi.sku_price * oi.count) AS subtotal,
                   o.receiver_name, o.receiver_phone, o.receiver_address
            FROM order_item oi
            JOIN `order` o ON o.id = oi.order_id AND o.is_deleted = 0
            LEFT JOIN product_spu p ON p.id = oi.spu_id
            WHERE oi.is_deleted = 0 AND oi.merchant_id = #{merchantId}
              <if test="status != null and status != ''"> AND o.status = #{status} </if>
            ORDER BY o.create_time DESC
            </script>
            """)
    List<org.wpy.vo.OrderExportRowVO> selectExportRowsByMerchant(@Param("merchantId") Long merchantId,
                                                                 @Param("status") String status);
}
