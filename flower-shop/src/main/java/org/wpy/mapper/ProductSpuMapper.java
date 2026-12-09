package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.wpy.entity.ProductSpu;
import org.wpy.vo.PriceBandVO;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ProductSpuMapper extends BaseMapper<ProductSpu> {

    /**
     * 商家后台：按商家分页查询自己的商品（可选关键词、上下架状态）
     * 商家数据隔离的核心查询
     */
    @Select("""
            SELECT * FROM product_spu
            WHERE is_deleted = 0 AND merchant_id = #{merchantId}
              AND (#{keyword} IS NULL OR #{keyword} = '' OR name LIKE CONCAT('%', #{keyword}, '%'))
              AND (#{status} IS NULL OR status = #{status})
            ORDER BY create_time DESC
            """)
    IPage<ProductSpu> selectPageByMerchant(IPage<ProductSpu> page,
                                           @Param("merchantId") Long merchantId,
                                           @Param("keyword") String keyword,
                                           @Param("status") Integer status);

    /** 商家在售/下架商品数量统计 */
    @Select("SELECT COUNT(*) FROM product_spu WHERE is_deleted = 0 AND merchant_id = #{merchantId} AND status = #{status}")
    Long countByMerchantAndStatus(@Param("merchantId") Long merchantId, @Param("status") Integer status);

    /** 平台看板：在售商品按最低售价的价格带分布 */
    @Select("""
            SELECT CASE
                     WHEN t.minPrice < 100 THEN '99元以下'
                     WHEN t.minPrice < 200 THEN '100-199元'
                     WHEN t.minPrice < 300 THEN '200-299元'
                     ELSE '300元以上'
                   END AS name,
                   COUNT(*) AS productCount
            FROM (
                SELECT p.id, MIN(k.price) AS minPrice
                FROM product_spu p
                JOIN product_sku k ON k.spu_id = p.id AND k.is_deleted = 0
                WHERE p.is_deleted = 0 AND p.status = 1
                GROUP BY p.id
            ) t
            GROUP BY name
            ORDER BY MIN(t.minPrice)
            """)
    List<PriceBandVO> selectPriceBandStats();

    /** 前台：某分类下上架商品 */
    @Select("SELECT * FROM product_spu WHERE is_deleted = 0 AND status = 1 AND category_id = #{categoryId} ORDER BY create_time DESC")
    List<ProductSpu> selectOnSaleByCategory(@Param("categoryId") Long categoryId);

    /**
     * 前台商品列表：只查上架商品，联表带出最低价（用于列表页展示「¥xx 起」）
     * 支持：分类、关键词（商品名 + 描述）、价格区间（按最低价过滤）、排序（综合/价格升降）
     * GROUP BY p.id 时 p.* 依赖主键函数决定，MySQL 8 的 ONLY_FULL_GROUP_BY 也允许
     */
    @Select("""
            <script>
            SELECT p.*, MIN(k.price) AS min_price FROM product_spu p
            LEFT JOIN product_sku k ON k.spu_id = p.id AND k.is_deleted = 0
            WHERE p.is_deleted = 0 AND p.status = 1
              <if test="categoryId != null"> AND p.category_id = #{categoryId} </if>
              <if test="merchantId != null"> AND p.merchant_id = #{merchantId} </if>
              <if test="keyword != null and keyword != ''">
                AND (p.name LIKE CONCAT('%', #{keyword}, '%') OR p.description LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            GROUP BY p.id
            <if test="minPrice != null or maxPrice != null">
              HAVING 1 = 1
              <if test="minPrice != null"> AND MIN(k.price) &gt;= #{minPrice} </if>
              <if test="maxPrice != null"> AND MIN(k.price) &lt;= #{maxPrice} </if>
            </if>
            <choose>
              <when test='sort != null and sort == "price_asc"'> ORDER BY min_price ASC, p.id DESC </when>
              <when test='sort != null and sort == "price_desc"'> ORDER BY min_price DESC, p.id DESC </when>
              <otherwise> ORDER BY p.create_time DESC </otherwise>
            </choose>
            </script>
            """)
    IPage<ProductSpu> selectPageOnSale(IPage<ProductSpu> page,
                                       @Param("categoryId") Long categoryId,
                                       @Param("merchantId") Long merchantId,
                                       @Param("keyword") String keyword,
                                       @Param("minPrice") BigDecimal minPrice,
                                       @Param("maxPrice") BigDecimal maxPrice,
                                       @Param("sort") String sort);

    /** 商家商品导出（不分页，SPU 维度带规格数、价格区间、库存汇总） */
    @Select("""
            <script>
            SELECT p.id, p.name, c.name AS category_name, COUNT(k.id) AS sku_count,
                   MIN(k.price) AS min_price, MAX(k.price) AS max_price,
                   IFNULL(SUM(k.stock), 0) AS total_stock, p.status,
                   DATE_FORMAT(p.create_time, '%Y-%m-%d %H:%i:%s') AS create_time
            FROM product_spu p
            LEFT JOIN product_sku k ON k.spu_id = p.id AND k.is_deleted = 0
            LEFT JOIN category c ON c.id = p.category_id
            WHERE p.is_deleted = 0 AND p.merchant_id = #{merchantId}
              <if test="keyword != null and keyword != ''"> AND p.name LIKE CONCAT('%', #{keyword}, '%') </if>
              <if test="status != null"> AND p.status = #{status} </if>
            GROUP BY p.id
            ORDER BY p.create_time DESC
            </script>
            """)
    List<org.wpy.vo.ProductExportVO> selectExportByMerchant(@Param("merchantId") Long merchantId,
                                                            @Param("keyword") String keyword,
                                                            @Param("status") Integer status);

    /** 管理员：全量商品分页（可按商家、关键词、状态筛选） */
    @Select("""
            <script>
            SELECT p.* FROM product_spu p
            WHERE p.is_deleted = 0
              <if test="merchantId != null"> AND p.merchant_id = #{merchantId} </if>
              <if test="keyword != null and keyword != ''"> AND p.name LIKE CONCAT('%', #{keyword}, '%') </if>
              <if test="status != null"> AND p.status = #{status} </if>
            ORDER BY p.create_time DESC
            </script>
            """)
    IPage<ProductSpu> selectPageForAdmin(IPage<ProductSpu> page,
                                         @Param("merchantId") Long merchantId,
                                         @Param("keyword") String keyword,
                                         @Param("status") Integer status);

    /** 分类下是否还有商品（删除分类前校验） */
    @Select("SELECT COUNT(*) FROM product_spu WHERE is_deleted = 0 AND category_id = #{categoryId}")
    Long countByCategory(@Param("categoryId") Long categoryId);

    /** 商家商品总数（含下架） */
    @Select("SELECT COUNT(*) FROM product_spu WHERE is_deleted = 0 AND merchant_id = #{merchantId}")
    Long countByMerchant(@Param("merchantId") Long merchantId);
}
