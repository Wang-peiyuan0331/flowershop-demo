package org.wpy.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.CustomerRegisterDTO;
import org.wpy.dto.LoginDTO;
import org.wpy.dto.MerchantRegisterDTO;
import org.wpy.dto.PasswordUpdateDTO;
import org.wpy.dto.ProfileUpdateDTO;
import org.wpy.service.UserService;
import org.wpy.util.Result;
import org.wpy.vo.LoginVO;
import org.wpy.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 认证接口（/api/auth/**）
 * login / register / merchant/register 为公开接口，其余需携带 JWT
 */
@Tag(name = "认证与账号", description = "登录、注册、当前用户信息、个人资料与密码修改")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /** 通用登录（三种角色共用，登录后按 role 分流前端路由） */
    @Operation(summary = "通用登录（三种角色共用，返回 JWT 与角色）")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return Result.success("登录成功", userService.login(dto));
    }

    /** 顾客注册 */
    @Operation(summary = "顾客注册")
    @PostMapping("/register")
    public Result<LoginVO> register(@RequestBody @Valid CustomerRegisterDTO dto) {
        return Result.success("注册成功", userService.registerCustomer(dto));
    }

    /** 商家入驻 */
    @Operation(summary = "商家入驻（同时创建店铺）")
    @PostMapping("/merchant/register")
    public Result<LoginVO> registerMerchant(@RequestBody @Valid MerchantRegisterDTO dto) {
        return Result.success("入驻成功", userService.registerMerchant(dto));
    }

    /** 当前登录用户信息（前端刷新后校验登录态） */
    @Operation(summary = "当前登录用户信息")
    @GetMapping("/info")
    public Result<UserInfoVO> info() {
        return Result.success(userService.currentUserInfo());
    }

    /** 修改个人资料：昵称 / 手机号 / 头像（三种角色通用） */
    @Operation(summary = "修改个人资料（昵称 / 手机号 / 头像）")
    @PutMapping("/profile")
    public Result<UserInfoVO> updateProfile(@RequestBody @Valid ProfileUpdateDTO dto) {
        return Result.success("资料已更新", userService.updateProfile(dto));
    }

    /** 修改登录密码：校验原密码，成功后需用新密码重新登录 */
    @Operation(summary = "修改登录密码（成功后旧 token 失效）")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid PasswordUpdateDTO dto) {
        userService.changePassword(dto);
        return Result.success("密码已修改，请使用新密码重新登录", null);
    }

    /** 退出登录：JWT 无状态，前端删除本地 token 即可，这里仅作语义返回 */
    @Operation(summary = "退出登录（前端清除 token 即可）")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("已退出登录", null);
    }
}
