package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.wpy.entity.ProductSku;

import java.util.List;

@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSku> {

    @Select("SELECT * FROM product_sku WHERE is_deleted = 0 AND spu_id = #{spuId} ORDER BY price ASC")
    List<ProductSku> selectBySpuId(@Param("spuId") Long spuId);

    /**
     * 下单扣库存：SQL 层用 stock >= count 做条件更新，天然防超卖（返回 0 表示库存不足）
     */
    @Update("""
            UPDATE product_sku
            SET stock = stock - #{count}, update_time = NOW()
            WHERE id = #{skuId} AND stock >= #{count} AND is_deleted = 0
            """)
    int deductStock(@Param("skuId") Long skuId, @Param("count") Integer count);

    /** 取消订单回滚库存 */
    @Update("UPDATE product_sku SET stock = stock + #{count}, update_time = NOW() WHERE id = #{skuId} AND is_deleted = 0")
    int restoreStock(@Param("skuId") Long skuId, @Param("count") Integer count);
}
