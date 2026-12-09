package org.wpy.service;

import org.wpy.dto.CartAddDTO;
import org.wpy.dto.CartUpdateDTO;
import org.wpy.vo.CartItemVO;

import java.util.List;

public interface CartService {

    /** 我的购物车列表（含小计、可结算标记） */
    List<CartItemVO> list();

    /** 加入购物车（同 SKU 自动累加数量） */
    void add(CartAddDTO dto);

    /** 修改数量 */
    void updateCount(CartUpdateDTO dto);

    /** 删除购物车某行 */
    void remove(Long id);

    /** 清空购物车 */
    void clear();

    /** 购物车商品总件数 */
    Integer count();
}
