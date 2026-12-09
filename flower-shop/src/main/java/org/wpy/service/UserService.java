package org.wpy.service;

import org.wpy.dto.CustomerRegisterDTO;
import org.wpy.dto.LoginDTO;
import org.wpy.dto.MerchantRegisterDTO;
import org.wpy.dto.PasswordUpdateDTO;
import org.wpy.dto.ProfileUpdateDTO;
import org.wpy.vo.LoginVO;
import org.wpy.vo.UserInfoVO;

public interface UserService {

    /** 登录：校验密码与状态，签发 JWT */
    LoginVO login(LoginDTO dto);

    /** 顾客注册 */
    LoginVO registerCustomer(CustomerRegisterDTO dto);

    /** 商家入驻：创建 MERCHANT 用户 + 店铺 */
    LoginVO registerMerchant(MerchantRegisterDTO dto);

    /** 当前登录用户信息 */
    UserInfoVO currentUserInfo();

    /** 修改当前登录用户资料（昵称 / 手机号 / 头像） */
    UserInfoVO updateProfile(ProfileUpdateDTO dto);

    /** 修改登录密码：校验原密码，成功后需重新登录 */
    void changePassword(PasswordUpdateDTO dto);
}
