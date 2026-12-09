package org.wpy.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.wpy.constant.RoleEnum;
import org.wpy.entity.User;
import org.wpy.mapper.UserMapper;

/**
 * 启动初始化：确保系统至少有一个 ADMIN 账号。
 * 只在「不存在任何 ADMIN 角色账号」时创建一次，重复启动不会重复插入；
 * 已存在则跳过，不会覆盖已有管理员密码。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:Admin@123456}")
    private String adminPassword;

    @Value("${app.admin.nickname:平台管理员}")
    private String adminNickname;

    @Override
    public void run(String... args) {
        Long adminCount = userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getRole, RoleEnum.ADMIN.getCode()));

        if (adminCount != null && adminCount > 0) {
            log.info("已存在 ADMIN 账号 {} 个，跳过管理员初始化", adminCount);
            return;
        }

        // 账号可能被普通用户占用，避免唯一索引冲突
        if (userMapper.selectByUsername(adminUsername) != null) {
            log.warn("账号 {} 已被占用，管理员初始化跳过，请修改 app.admin.username 后重启", adminUsername);
            return;
        }

        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setNickname(adminNickname);
        admin.setRole(RoleEnum.ADMIN.getCode());
        admin.setStatus(1);
        admin.setIsDeleted(0);
        userMapper.insert(admin);

        log.warn("""
                已创建平台管理员账号：
                  账号：{}
                  密码：{}（初始密码，请尽快修改）
                """, adminUsername, adminPassword);
    }
}
