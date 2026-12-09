package org.wpy.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 管理员操作审计注解：标在平台后台的写操作/敏感操作接口上，
 * 由 AdminOperationLogAspect 统一落库，记录操作人、动作、参数与结果。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdminLog {

    /** 业务模块，例如：分类管理 / 用户管理 / 订单管理 */
    String module();

    /** 操作动作，例如：新增分类 / 禁用用户 / 导出订单 */
    String action();
}
