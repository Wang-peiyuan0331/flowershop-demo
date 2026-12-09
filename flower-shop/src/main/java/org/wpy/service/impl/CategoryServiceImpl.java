package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.wpy.dto.CategoryDTO;
import org.wpy.entity.Category;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.CategoryMapper;
import org.wpy.mapper.ProductSpuMapper;
import org.wpy.service.CategoryService;
import org.wpy.vo.CategoryVO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private static final Long ROOT_PARENT = 0L;

    private final CategoryMapper categoryMapper;
    private final ProductSpuMapper productSpuMapper;

    @Override
    public List<CategoryVO> listAll() {
        List<Category> list = categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery()
                        .orderByAsc(Category::getParentId)
                        .orderByDesc(Category::getSort));
        return list.stream().map(this::toVO).toList();
    }

    @Override
    public List<CategoryVO> tree(boolean onlyEnabled) {
        List<Category> list = categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery()
                        .eq(onlyEnabled, Category::getStatus, 1)
                        .orderByDesc(Category::getSort)
                        .orderByAsc(Category::getId));
        return buildTree(list);
    }

    @Override
    public CategoryVO create(CategoryDTO dto) {
        Long parentId = normalizeParent(dto.getParentId());
        checkParentExists(parentId);

        Category category = new Category();
        category.setParentId(parentId);
        category.setName(dto.getName().trim());
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        category.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        categoryMapper.insert(category);
        return toVO(category);
    }

    @Override
    public CategoryVO update(CategoryDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("分类 id 不能为空");
        }
        Category exist = categoryMapper.selectById(dto.getId());
        if (exist == null) {
            throw BusinessException.badRequest("分类不存在");
        }

        Long parentId = normalizeParent(dto.getParentId());
        if (parentId.equals(dto.getId())) {
            throw BusinessException.badRequest("不能把自己设为父分类");
        }
        checkParentExists(parentId);
        checkNoCycle(dto.getId(), parentId);

        exist.setParentId(parentId);
        exist.setName(dto.getName().trim());
        if (dto.getSort() != null) {
            exist.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            exist.setStatus(dto.getStatus());
        }
        categoryMapper.updateById(exist);
        return toVO(exist);
    }

    @Override
    public void delete(Long id) {
        Category exist = categoryMapper.selectById(id);
        if (exist == null) {
            throw BusinessException.badRequest("分类不存在");
        }
        Long childCount = categoryMapper.selectCount(
                Wrappers.<Category>lambdaQuery().eq(Category::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw BusinessException.badRequest("该分类下还有子分类，请先删除子分类");
        }
        Long productCount = productSpuMapper.countByCategory(id);
        if (productCount != null && productCount > 0) {
            throw BusinessException.badRequest("该分类下还有 " + productCount + " 个商品，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private Long normalizeParent(Long parentId) {
        return parentId == null ? ROOT_PARENT : parentId;
    }

    private void checkParentExists(Long parentId) {
        if (ROOT_PARENT.equals(parentId)) {
            return;
        }
        if (categoryMapper.selectById(parentId) == null) {
            throw BusinessException.badRequest("父分类不存在");
        }
    }

    /** 防止把父分类挂到自己的子孙下面形成环 */
    private void checkNoCycle(Long id, Long parentId) {
        Long cursor = parentId;
        int depth = 0;
        while (cursor != null && !ROOT_PARENT.equals(cursor)) {
            if (cursor.equals(id)) {
                throw BusinessException.badRequest("不能把分类挂到自己的子分类下");
            }
            Category parent = categoryMapper.selectById(cursor);
            cursor = parent == null ? null : parent.getParentId();
            if (++depth > 10) {
                throw BusinessException.badRequest("分类层级过深，请检查数据");
            }
        }
    }

    private CategoryVO toVO(Category c) {
        CategoryVO vo = new CategoryVO();
        vo.setId(c.getId());
        vo.setParentId(c.getParentId());
        vo.setName(c.getName());
        vo.setSort(c.getSort());
        vo.setStatus(c.getStatus());
        return vo;
    }

    private List<CategoryVO> buildTree(List<Category> list) {
        Map<Long, CategoryVO> map = new LinkedHashMap<>();
        List<CategoryVO> roots = new ArrayList<>();

        for (Category c : list) {
            map.put(c.getId(), toVO(c));
        }
        for (Category c : list) {
            CategoryVO vo = map.get(c.getId());
            CategoryVO parent = map.get(c.getParentId());
            if (parent != null) {
                parent.getChildren().add(vo);
            } else {
                // 父分类被禁用/不存在时，子分类上浮为根节点，避免前台丢失
                roots.add(vo);
            }
        }
        Comparator<CategoryVO> bySort = Comparator
                .comparing((CategoryVO v) -> v.getSort() == null ? 0 : v.getSort())
                .reversed();
        roots.sort(bySort);
        map.values().forEach(v -> v.getChildren().sort(bySort));
        return roots;
    }
}
