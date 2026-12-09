package org.wpy.service;

import org.wpy.dto.ShopProfileDTO;
import org.wpy.vo.ShopProfileVO;

public interface MerchantShopService {

    /** 当前商家店铺资料 */
    ShopProfileVO getProfile();

    /** 修改店铺名称、Logo、简介 */
    ShopProfileVO updateShop(ShopProfileDTO dto);
}
