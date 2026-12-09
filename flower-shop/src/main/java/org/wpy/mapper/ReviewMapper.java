package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.*;
import org.wpy.entity.Review;
import org.wpy.vo.ReviewVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 按订单明细查评价，**不过滤逻辑删除**。
     * uk_order_item 唯一索引把已删除行也算在内，顾客删评价后重新评价必须复用旧行。
     */
    @Select("SELECT * FROM review WHERE order_item_id = #{orderItemId} LIMIT 1")
    Review selectRawByOrderItem(@Param("orderItemId") Long orderItemId);

    /** 复用已逻辑删除的评价行：恢复并覆盖为新内容 */
    @Update("""
            UPDATE review SET rating = #{r.rating}, content = #{r.content}, images = #{r.images},
                   is_anonymous = #{r.isAnonymous}, reply = NULL, reply_time = NULL,
                   is_deleted = 0, update_time = NOW()
            WHERE id = #{r.id}
            """)
    int restore(@Param("r") Review review);

    /** 单条评价（带商品名、规格、昵称），提交评价后回显用 */
    @Select("""
            SELECT r.*, p.name AS product_name, p.main_image, s.spec_name, u.nickname AS user_nickname
            FROM review r
            LEFT JOIN product_spu p ON p.id = r.spu_id
            LEFT JOIN product_sku s ON s.id = r.sku_id
            LEFT JOIN `user` u ON u.id = r.user_id
            WHERE r.is_deleted = 0 AND r.id = #{id}
            """)
    ReviewVO selectVoById(@Param("id") Long id);

    /** 顾客：我的评价分页（联表带商品名、规格） */
    @Select("""
            SELECT r.*, p.name AS product_name, p.main_image, s.spec_name
            FROM review r
            LEFT JOIN product_spu p ON p.id = r.spu_id
            LEFT JOIN product_sku s ON s.id = r.sku_id
            WHERE r.is_deleted = 0 AND r.user_id = #{userId}
            ORDER BY r.create_time DESC
            """)
    IPage<ReviewVO> selectPageByUser(IPage<ReviewVO> page, @Param("userId") Long userId);

    /** 前台：某商品的评价列表 */
    @Select("""
            SELECT r.*, p.name AS product_name, p.main_image, s.spec_name, u.nickname AS user_nickname
            FROM review r
            LEFT JOIN product_spu p ON p.id = r.spu_id
            LEFT JOIN product_sku s ON s.id = r.sku_id
            LEFT JOIN `user` u ON u.id = r.user_id
            WHERE r.is_deleted = 0 AND r.spu_id = #{spuId}
            ORDER BY r.create_time DESC
            """)
    IPage<ReviewVO> selectPageBySpu(IPage<ReviewVO> page, @Param("spuId") Long spuId);

    /** 商家：本店评价分页（replyStatus：0 未回复，1 已回复，null 全部） */
    @Select("""
            <script>
            SELECT r.*, p.name AS product_name, p.main_image, s.spec_name, u.nickname AS user_nickname
            FROM review r
            LEFT JOIN product_spu p ON p.id = r.spu_id
            LEFT JOIN product_sku s ON s.id = r.sku_id
            LEFT JOIN `user` u ON u.id = r.user_id
            WHERE r.is_deleted = 0 AND r.merchant_id = #{merchantId}
              <if test="replyStatus != null">
                <choose>
                  <when test="replyStatus == 1"> AND r.reply IS NOT NULL </when>
                  <otherwise> AND r.reply IS NULL </otherwise>
                </choose>
              </if>
            ORDER BY r.create_time DESC
            </script>
            """)
    IPage<ReviewVO> selectPageByMerchant(IPage<ReviewVO> page,
                                         @Param("merchantId") Long merchantId,
                                         @Param("replyStatus") Integer replyStatus);

    /** 管理员：全量评价分页（可按商品名/内容关键词、星级筛选） */
    @Select("""
            <script>
            SELECT r.*, p.name AS product_name, p.main_image, s.spec_name, u.nickname AS user_nickname,
                   m.shop_name
            FROM review r
            LEFT JOIN product_spu p ON p.id = r.spu_id
            LEFT JOIN product_sku s ON s.id = r.sku_id
            LEFT JOIN `user` u ON u.id = r.user_id
            LEFT JOIN merchant m ON m.id = r.merchant_id
            WHERE r.is_deleted = 0
              <if test="keyword != null and keyword != ''">
                AND (p.name LIKE CONCAT('%', #{keyword}, '%') OR r.content LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="rating != null"> AND r.rating = #{rating} </if>
            ORDER BY r.create_time DESC
            </script>
            """)
    IPage<ReviewVO> selectPageForAdmin(IPage<ReviewVO> page,
                                       @Param("keyword") String keyword,
                                       @Param("rating") Integer rating);

    /** 商品评价数 */
    @Select("SELECT COUNT(*) FROM review WHERE is_deleted = 0 AND spu_id = #{spuId}")
    Long countBySpu(@Param("spuId") Long spuId);

    /** 商品平均评分（无评价时返回 0） */
    @Select("SELECT IFNULL(AVG(rating), 0) FROM review WHERE is_deleted = 0 AND spu_id = #{spuId}")
    BigDecimal avgRatingBySpu(@Param("spuId") Long spuId);

    /** 各星级数量分布 */
    @Select("SELECT rating, COUNT(*) AS cnt FROM review WHERE is_deleted = 0 AND spu_id = #{spuId} GROUP BY rating")
    List<Map<String, Object>> ratingDistribution(@Param("spuId") Long spuId);
}
