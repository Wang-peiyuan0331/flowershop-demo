package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.wpy.entity.Favorite;
import org.wpy.vo.FavoriteItemVO;
import org.wpy.vo.ShopFavoriteVO;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    /** 含已逻辑删除行，用于唯一索引冲突时恢复（uk_user_target） */
    @Select("""
            SELECT * FROM favorite
            WHERE user_id = #{userId} AND target_type = #{targetType} AND target_id = #{targetId}
            LIMIT 1
            """)
    Favorite selectRaw(@Param("userId") Long userId,
                       @Param("targetType") String targetType,
                       @Param("targetId") Long targetId);

    /** 恢复已取消的收藏（唯一键已存在，不能重新 insert） */
    @Update("UPDATE favorite SET is_deleted = 0, create_time = NOW() WHERE id = #{id}")
    int restore(@Param("id") Long id);

    /** 取消收藏 */
    @Update("""
            UPDATE favorite SET is_deleted = 1
            WHERE user_id = #{userId} AND target_type = #{targetType} AND target_id = #{targetId} AND is_deleted = 0
            """)
    int cancel(@Param("userId") Long userId,
               @Param("targetType") String targetType,
               @Param("targetId") Long targetId);

    /** 是否已收藏 */
    @Select("""
            SELECT COUNT(*) FROM favorite
            WHERE is_deleted = 0 AND user_id = #{userId}
              AND target_type = #{targetType} AND target_id = #{targetId}
            """)
    Long count(@Param("userId") Long userId,
               @Param("targetType") String targetType,
               @Param("targetId") Long targetId);

    /** 我收藏的商品：带商品名称、主图、状态、店铺名、最低价 */
    @Select("""
            SELECT f.id, f.target_id AS spu_id, f.create_time,
                   p.name AS spu_name, p.main_image, p.status AS spu_status, p.merchant_id,
                   m.shop_name, MIN(k.price) AS min_price
            FROM favorite f
            JOIN product_spu p ON p.id = f.target_id AND p.is_deleted = 0
            LEFT JOIN product_sku k ON k.spu_id = p.id AND k.is_deleted = 0
            LEFT JOIN merchant m ON m.id = p.merchant_id AND m.is_deleted = 0
            WHERE f.is_deleted = 0 AND f.user_id = #{userId} AND f.target_type = 'SPU'
            GROUP BY f.id, f.target_id, f.create_time, p.name, p.main_image, p.status, p.merchant_id, m.shop_name
            ORDER BY f.create_time DESC
            """)
    IPage<FavoriteItemVO> selectPageWithProduct(IPage<FavoriteItemVO> page, @Param("userId") Long userId);

    /** 我收藏的店铺：带店铺资料、在售商品数 */
    @Select("""
            SELECT f.id, f.target_id AS merchant_id, f.create_time,
                   m.shop_name, m.shop_logo, m.shop_desc, m.status,
                   (SELECT COUNT(*) FROM product_spu p WHERE p.merchant_id = m.id
                      AND p.is_deleted = 0 AND p.status = 1) AS product_count
            FROM favorite f
            JOIN merchant m ON m.id = f.target_id AND m.is_deleted = 0
            WHERE f.is_deleted = 0 AND f.user_id = #{userId} AND f.target_type = 'SHOP'
            ORDER BY f.create_time DESC
            """)
    IPage<ShopFavoriteVO> selectPageWithShop(IPage<ShopFavoriteVO> page, @Param("userId") Long userId);
}
