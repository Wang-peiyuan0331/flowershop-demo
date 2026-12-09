package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.wpy.entity.AfterSale;
import org.wpy.vo.AfterSaleVO;

@Mapper
public interface AfterSaleMapper extends BaseMapper<AfterSale> {

    /** 同一订单是否存在待处理的售后申请 */
    @Select("SELECT COUNT(*) FROM after_sale WHERE is_deleted = 0 AND order_id = #{orderId} AND status = 'PENDING'")
    Long countPendingByOrder(@Param("orderId") Long orderId);

    /** 顾客：我的售后分页，带店铺名、订单金额与商品名汇总 */
    @Select("""
            SELECT a.*, o.total_amount AS order_amount, o.receiver_name, o.receiver_phone, o.receiver_address,
                   m.shop_name, u.nickname AS buyer_nickname,
                   (SELECT GROUP_CONCAT(DISTINCT p.name SEPARATOR '、')
                      FROM order_item oi
                      JOIN product_spu p ON p.id = oi.spu_id
                     WHERE oi.is_deleted = 0 AND oi.order_id = a.order_id) AS product_summary
            FROM after_sale a
            LEFT JOIN `order` o ON o.id = a.order_id
            LEFT JOIN `user` u ON u.id = a.user_id
            LEFT JOIN merchant m ON m.id = a.merchant_id AND m.is_deleted = 0
            WHERE a.is_deleted = 0 AND a.user_id = #{userId}
            ORDER BY a.create_time DESC
            """)
    IPage<AfterSaleVO> selectPageByUser(IPage<AfterSaleVO> page, @Param("userId") Long userId);

    /** 商家：本店售后分页（status 可空） */
    @Select("""
            <script>
            SELECT a.*, o.total_amount AS order_amount, o.receiver_name, o.receiver_phone, o.receiver_address,
                   m.shop_name, u.nickname AS buyer_nickname,
                   (SELECT GROUP_CONCAT(DISTINCT p.name SEPARATOR '、')
                      FROM order_item oi
                      JOIN product_spu p ON p.id = oi.spu_id
                     WHERE oi.is_deleted = 0 AND oi.order_id = a.order_id) AS product_summary
            FROM after_sale a
            LEFT JOIN `order` o ON o.id = a.order_id
            LEFT JOIN `user` u ON u.id = a.user_id
            LEFT JOIN merchant m ON m.id = a.merchant_id AND m.is_deleted = 0
            WHERE a.is_deleted = 0 AND a.merchant_id = #{merchantId}
              <if test="status != null and status != ''"> AND a.status = #{status} </if>
            ORDER BY a.create_time DESC
            </script>
            """)
    IPage<AfterSaleVO> selectPageByMerchant(IPage<AfterSaleVO> page,
                                            @Param("merchantId") Long merchantId,
                                            @Param("status") String status);

    /** 单条售后详情，提交后回显用 */
    @Select("""
            SELECT a.*, o.total_amount AS order_amount, o.receiver_name, o.receiver_phone, o.receiver_address,
                   m.shop_name, u.nickname AS buyer_nickname,
                   (SELECT GROUP_CONCAT(DISTINCT p.name SEPARATOR '、')
                      FROM order_item oi
                      JOIN product_spu p ON p.id = oi.spu_id
                     WHERE oi.is_deleted = 0 AND oi.order_id = a.order_id) AS product_summary
            FROM after_sale a
            LEFT JOIN `order` o ON o.id = a.order_id
            LEFT JOIN `user` u ON u.id = a.user_id
            LEFT JOIN merchant m ON m.id = a.merchant_id AND m.is_deleted = 0
            WHERE a.is_deleted = 0 AND a.id = #{id}
            """)
    AfterSaleVO selectVoById(@Param("id") Long id);
}
