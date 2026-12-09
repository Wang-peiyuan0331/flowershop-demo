package org.wpy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 鲜花电商系统启动类
 * 角色：CUSTOMER 顾客 / MERCHANT 商家 / ADMIN 平台管理员
 */
@SpringBootApplication
@MapperScan("org.wpy.mapper")
public class FlowerShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlowerShopApplication.class, args);
    }
}
