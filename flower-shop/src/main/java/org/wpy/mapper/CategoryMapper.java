package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.wpy.entity.Category;
import org.wpy.vo.CategoryStatVO;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /** 平台看板：各启用分类的在售商品与规格数量（取前 8 个） */
    @Select("""
            SELECT c.id AS categoryId, c.name,
                   COUNT(DISTINCT p.id) AS productCount,
                   COUNT(DISTINCT k.id) AS skuCount
            FROM category c
            LEFT JOIN product_spu p
              ON p.category_id = c.id AND p.is_deleted = 0 AND p.status = 1
            LEFT JOIN product_sku k
              ON k.spu_id = p.id AND k.is_deleted = 0
            WHERE c.is_deleted = 0 AND c.status = 1
            GROUP BY c.id, c.name, c.sort
            ORDER BY skuCount DESC, productCount DESC, c.sort DESC, c.id ASC
            LIMIT 8
            """)
    List<CategoryStatVO> selectProductStats();
}
