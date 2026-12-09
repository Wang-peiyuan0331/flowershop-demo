package org.wpy.service;

import org.wpy.vo.ShopDetailVO;

/**
 * 前台店铺主页查询（免登录）
 */
public interface ShopService {

    /** 店铺主页信息（停用店铺也能看到，但前端会提示已停用） */
    ShopDetailVO detail(Long merchantId);
}
