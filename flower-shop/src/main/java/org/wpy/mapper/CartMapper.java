package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.wpy.entity.Cart;
import org.wpy.vo.CartItemVO;

import java.util.List;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    @Select("SELECT * FROM cart WHERE is_deleted = 0 AND user_id = #{userId} ORDER BY update_time DESC")
    List<Cart> selectByUserId(@Param("userId") Long userId);

    /**
     * 查询用户某个 SKU 的购物车行，**不过滤逻辑删除**。
     * 因为 uk_user_sku 唯一索引把已删除行也算在内，重新加购必须复用旧行，否则 insert 会撞唯一键。
     */
    @Select("SELECT * FROM cart WHERE user_id = #{userId} AND sku_id = #{skuId} LIMIT 1")
    Cart selectRawByUserAndSku(@Param("userId") Long userId, @Param("skuId") Long skuId);

    /** 复用已逻辑删除的购物车行：恢复并把数量改成最新值 */
    @Update("UPDATE cart SET count = #{count}, is_deleted = 0, update_time = NOW() WHERE id = #{id}")
    int restoreAndUpdateCount(@Param("id") Long id, @Param("count") Integer count);

    /** 清空购物车（逻辑删除） */
    @Update("UPDATE cart SET is_deleted = 1, update_time = NOW() WHERE user_id = #{userId} AND is_deleted = 0")
    int clearByUserId(@Param("userId") Long userId);

    /**
     * 购物车列表：联表带出 SKU 规格价格库存、SPU 名称主图状态、商家店铺名
     * 只返回商品仍存在的行（商品/SKU 已删除的脏数据不展示）
     */
    @Select("""
            SELECT c.id, c.count,
                   s.id AS sku_id, s.spec_name, s.price, s.stock, s.image AS sku_image,
                   p.id AS spu_id, p.name AS spu_name, p.main_image, p.status AS spu_status,
                   p.merchant_id, m.shop_name
            FROM cart c
            JOIN product_sku s ON s.id = c.sku_id AND s.is_deleted = 0
            JOIN product_spu p ON p.id = s.spu_id AND p.is_deleted = 0
            LEFT JOIN merchant m ON m.id = p.merchant_id AND m.is_deleted = 0
            WHERE c.is_deleted = 0 AND c.user_id = #{userId}
            ORDER BY c.update_time DESC
            """)
    List<CartItemVO> selectItemList(@Param("userId") Long userId);

    /** 购物车商品总件数（前端角标） */
    @Select("SELECT IFNULL(SUM(count), 0) FROM cart WHERE is_deleted = 0 AND user_id = #{userId}")
    Integer sumCountByUserId(@Param("userId") Long userId);
}
