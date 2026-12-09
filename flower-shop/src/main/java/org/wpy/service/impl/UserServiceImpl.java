package org.wpy.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wpy.constant.RoleEnum;
import org.wpy.dto.CustomerRegisterDTO;
import org.wpy.dto.LoginDTO;
import org.wpy.dto.MerchantRegisterDTO;
import org.wpy.dto.PasswordUpdateDTO;
import org.wpy.dto.ProfileUpdateDTO;
import org.wpy.entity.Merchant;
import org.wpy.entity.User;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.MerchantMapper;
import org.wpy.mapper.UserMapper;
import org.wpy.security.LoginUser;
import org.wpy.service.UserService;
import org.wpy.util.JwtUtil;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.LoginVO;
import org.wpy.vo.UserInfoVO;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Integer STATUS_ENABLED = 1;
    private static final Integer STATUS_DISABLED = 0;
    private static final Integer NOT_DELETED = 0;

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null || Objects.equals(user.getIsDeleted(), 1)) {
            throw BusinessException.badRequest("账号不存在");
        }
        if (!Objects.equals(user.getStatus(), STATUS_ENABLED)) {
            throw BusinessException.forbidden("账号已被禁用，请联系平台管理员");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw BusinessException.badRequest("账号或密码错误");
        }

        Long merchantId = null;
        String shopName = null;
        if (RoleEnum.MERCHANT.getCode().equals(user.getRole())) {
            Merchant merchant = merchantMapper.selectByUserId(user.getId());
            if (merchant == null || Objects.equals(merchant.getIsDeleted(), 1)) {
                throw BusinessException.forbidden("商家店铺信息不存在，请联系平台管理员");
            }
            if (!Objects.equals(merchant.getStatus(), STATUS_ENABLED)) {
                throw BusinessException.forbidden("店铺已被停用，请联系平台管理员");
            }
            merchantId = merchant.getId();
            shopName = merchant.getShopName();
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), merchantId,
                user.getTokenVersion());
        RoleEnum roleEnum = RoleEnum.of(user.getRole());

        return LoginVO.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .roleDesc(roleEnum == null ? null : roleEnum.getDesc())
                .merchantId(merchantId)
                .shopName(shopName)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO registerCustomer(CustomerRegisterDTO dto) {
        checkUsernameAvailable(dto.getUsername());
        checkPhoneAvailable(dto.getPhone());

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(blankToNull(dto.getPhone()));
        user.setNickname(blankToNull(dto.getNickname()) == null ? dto.getUsername() : dto.getNickname());
        user.setAvatar(dto.getAvatar());
        user.setRole(RoleEnum.CUSTOMER.getCode());
        user.setStatus(STATUS_ENABLED);
        user.setIsDeleted(NOT_DELETED);
        userMapper.insert(user);

        log.info("顾客注册成功：{}", user.getUsername());
        return login(buildLoginDTO(dto.getUsername(), dto.getPassword()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO registerMerchant(MerchantRegisterDTO dto) {
        checkUsernameAvailable(dto.getUsername());
        checkPhoneAvailable(dto.getPhone());

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(blankToNull(dto.getPhone()));
        user.setNickname(dto.getShopName());
        user.setRole(RoleEnum.MERCHANT.getCode());
        user.setStatus(STATUS_ENABLED);
        user.setIsDeleted(NOT_DELETED);
        userMapper.insert(user);

        Merchant merchant = new Merchant();
        merchant.setUserId(user.getId());
        merchant.setShopName(dto.getShopName());
        merchant.setShopLogo(dto.getShopLogo());
        merchant.setShopDesc(dto.getShopDesc());
        merchant.setStatus(STATUS_ENABLED);
        merchant.setIsDeleted(NOT_DELETED);
        merchantMapper.insert(merchant);

        log.info("商家入驻成功：{}，店铺：{}", user.getUsername(), merchant.getShopName());
        return login(buildLoginDTO(dto.getUsername(), dto.getPassword()));
    }

    @Override
    public UserInfoVO currentUserInfo() {
        LoginUser loginUser = SecurityUtils.currentUser();
        User user = userMapper.selectById(loginUser.getUserId());
        if (user == null || Objects.equals(user.getIsDeleted(), 1)) {
            throw new BusinessException(401, "账号不存在或已注销");
        }

        UserInfoVO.UserInfoVOBuilder builder = UserInfoVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .role(user.getRole())
                .roleDesc(RoleEnum.of(user.getRole()) == null ? null : RoleEnum.of(user.getRole()).getDesc());

        if (RoleEnum.MERCHANT.getCode().equals(user.getRole())) {
            Merchant merchant = merchantMapper.selectByUserId(user.getId());
            if (merchant != null) {
                builder.merchantId(merchant.getId())
                        .shopName(merchant.getShopName())
                        .shopLogo(merchant.getShopLogo());
            }
        }
        return builder.build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVO updateProfile(ProfileUpdateDTO dto) {
        Long userId = SecurityUtils.currentUserId();
        User user = userMapper.selectById(userId);
        if (user == null || Objects.equals(user.getIsDeleted(), 1)) {
            throw new BusinessException(401, "账号不存在或已注销");
        }

        if (dto.getNickname() != null) {
            String nickname = dto.getNickname().trim();
            user.setNickname(nickname.isEmpty() ? user.getUsername() : nickname);
        }

        if (dto.getPhone() != null) {
            String phone = dto.getPhone().trim();
            if (phone.isEmpty()) {
                user.setPhone(null);
            } else {
                if (!phone.equals(user.getPhone())) {
                    User exist = userMapper.selectByPhone(phone);
                    if (exist != null && !Objects.equals(exist.getId(), user.getId())) {
                        throw BusinessException.badRequest("手机号已被其他账号绑定，请更换");
                    }
                }
                user.setPhone(phone);
            }
        }

        if (dto.getAvatar() != null) {
            String avatar = dto.getAvatar().trim();
            if (avatar.length() > 500) {
                throw BusinessException.badRequest("头像地址过长");
            }
            user.setAvatar(avatar.isEmpty() ? null : avatar);
        }

        userMapper.updateById(user);
        log.info("用户资料更新成功：userId={}", userId);
        return currentUserInfo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordUpdateDTO dto) {
        Long userId = SecurityUtils.currentUserId();
        User user = userMapper.selectById(userId);
        if (user == null || Objects.equals(user.getIsDeleted(), 1)) {
            throw new BusinessException(401, "账号不存在或已注销");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw BusinessException.badRequest("原密码不正确");
        }
        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw BusinessException.badRequest("新密码不能与原密码相同");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        // 令牌版本 +1：让所有已签发的旧 token 立即失效
        user.setTokenVersion(user.getTokenVersion() == null ? 1 : user.getTokenVersion() + 1);
        userMapper.updateById(user);
        log.info("用户修改密码成功，旧 token 已失效：userId={}, tokenVersion={}", userId, user.getTokenVersion());
    }

    private void checkUsernameAvailable(String username) {
        User exist = userMapper.selectByUsername(username);
        if (exist != null) {
            throw BusinessException.badRequest("账号已被占用，请更换");
        }
    }

    private void checkPhoneAvailable(String phone) {
        if (phone == null || phone.isBlank()) {
            return;
        }
        User exist = userMapper.selectByPhone(phone);
        if (exist != null) {
            throw BusinessException.badRequest("手机号已被绑定，请更换");
        }
    }

    private LoginDTO buildLoginDTO(String username, String password) {
        LoginDTO dto = new LoginDTO();
        dto.setUsername(username);
        dto.setPassword(password);
        return dto;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
