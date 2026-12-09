package org.wpy.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.wpy.annotation.AdminLog;
import org.wpy.entity.AdminOperationLog;
import org.wpy.entity.User;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.UserMapper;
import org.wpy.security.LoginUser;
import org.wpy.service.AdminOperationLogService;
import org.wpy.util.Result;
import org.wpy.util.SecurityUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理员操作审计切面：环绕 @AdminLog 方法，记录成功/失败、参数与耗时。
 * 审计写入失败不会覆盖或影响原接口结果。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AdminOperationLogAspect {

    private static final int MAX_PARAMS_LENGTH = 4000;
    private static final int MAX_MESSAGE_LENGTH = 500;

    private final AdminOperationLogService adminOperationLogService;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(adminLog)")
    public Object around(ProceedingJoinPoint joinPoint, AdminLog adminLog) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            error = t;
            throw t;
        } finally {
            try {
                saveLog(joinPoint, adminLog, result, error, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("管理员操作日志记录异常：{}", e.getMessage());
            }
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, AdminLog adminLog,
                         Object result, Throwable error, long durationMs) {
        AdminOperationLog entity = new AdminOperationLog();
        entity.setModule(adminLog.module());
        entity.setAction(adminLog.action());
        entity.setDurationMs(durationMs);
        entity.setIsDeleted(0);

        HttpServletRequest request = currentRequest();
        if (request != null) {
            entity.setRequestMethod(request.getMethod());
            entity.setRequestUri(truncate(request.getRequestURI(), 255));
            entity.setIp(clientIp(request));
            entity.setRequestParams(extractParams(joinPoint, request));
        }

        fillOperator(entity);
        fillResult(entity, result, error);

        adminOperationLogService.record(entity);
    }

    private void fillOperator(AdminOperationLog entity) {
        try {
            LoginUser loginUser = SecurityUtils.currentUser();
            entity.setOperatorId(loginUser.getUserId());
            entity.setOperatorName(loginUser.getUsername());
            User user = userMapper.selectById(loginUser.getUserId());
            if (user != null && user.getNickname() != null && !user.getNickname().isBlank()) {
                entity.setOperatorNickname(user.getNickname());
            }
            if (user != null && user.getAvatar() != null && !user.getAvatar().isBlank()) {
                entity.setOperatorAvatar(user.getAvatar());
            }
        } catch (Exception e) {
            entity.setOperatorId(0L);
            entity.setOperatorName("unknown");
            entity.setOperatorNickname("未识别操作人");
        }
    }

    private void fillResult(AdminOperationLog entity, Object result, Throwable error) {
        if (error != null) {
            entity.setResultStatus(0);
            if (error instanceof BusinessException businessException) {
                entity.setResultMessage(truncate(businessException.getMessage(), MAX_MESSAGE_LENGTH));
            } else {
                String msg = error.getMessage() == null ? "无异常详情" : error.getMessage();
                entity.setResultMessage(truncate(error.getClass().getSimpleName() + "：" + msg, MAX_MESSAGE_LENGTH));
            }
            return;
        }
        if (result instanceof Result<?> r) {
            boolean success = r.getCode() != null && r.getCode() == 200;
            entity.setResultStatus(success ? 1 : 0);
            entity.setResultMessage(truncate(r.getMsg(), MAX_MESSAGE_LENGTH));
            return;
        }
        entity.setResultStatus(1);
        entity.setResultMessage("操作成功");
    }

    private String extractParams(ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        Map<String, Object> params = new LinkedHashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values == null) {
                params.put(key, null);
            } else if (values.length == 1) {
                params.put(key, values[0]);
            } else {
                params.put(key, values);
            }
        });

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] names = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (skipArg(arg)) {
                continue;
            }
            String name = names != null && i < names.length ? names[i] : ("arg" + i);
            params.putIfAbsent(name, arg);
        }

        if (params.isEmpty()) {
            return null;
        }
        try {
            String json = objectMapper.writeValueAsString(params);
            // 管理员接口当前不含密码，仍做一层兜底，避免未来复用注解时泄露敏感字段
            json = json.replaceAll("(?i)\"(password|oldPassword|newPassword|secret|token)\"\\s*:\\s*\"[^\"]*\"",
                    "\"$1\":\"***\"");
            return truncate(json, MAX_PARAMS_LENGTH);
        } catch (Exception e) {
            return truncate(String.valueOf(params), MAX_PARAMS_LENGTH);
        }
    }

    private boolean skipArg(Object arg) {
        return arg == null
                || arg instanceof ServletRequest
                || arg instanceof ServletResponse
                || arg instanceof MultipartFile
                || arg instanceof BindingResult;
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String first = forwarded.split(",")[0].trim();
            return truncate(first, 64);
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return truncate(realIp, 64);
        }
        return truncate(request.getRemoteAddr(), 64);
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 1) + "…";
    }
}
