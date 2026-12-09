package org.wpy.service;

import org.wpy.dto.CategoryDTO;
import org.wpy.vo.CategoryVO;

import java.util.List;

public interface CategoryService {

    /** 后台：全部分类（平铺，按父级、排序号排列） */
    List<CategoryVO> listAll();

    /** 树形结构：onlyEnabled=true 时只返回启用分类（前台用） */
    List<CategoryVO> tree(boolean onlyEnabled);

    /** 新增分类 */
    CategoryVO create(CategoryDTO dto);

    /** 修改分类 */
    CategoryVO update(CategoryDTO dto);

    /** 删除分类（有子分类或仍有商品时禁止） */
    void delete(Long id);
}
