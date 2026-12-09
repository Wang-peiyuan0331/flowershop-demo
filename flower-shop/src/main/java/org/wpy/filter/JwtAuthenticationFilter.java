package org.wpy.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.wpy.entity.User;
import org.wpy.mapper.UserMapper;
import org.wpy.security.LoginUser;
import org.wpy.util.JwtUtil;
import org.wpy.util.Result;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * JWT 认证过滤器：
 * 1. 取 Authorization: Bearer xxx
 * 2. 校验签名与过期
 * 3. 把 role 转成 ROLE_CUSTOMER / ROLE_MERCHANT / ROLE_ADMIN 权限
 * 4. 放入 SecurityContext，供 @PreAuthorize 与 SecurityUtils 使用
 *
 * 无 token 时直接放行，由 SecurityConfig 的 AuthenticationEntryPoint 决定是否 401；
 * token 非法时立即返回 401，避免前端拿到空上下文的奇怪行为。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HEADER);
        if (header == null || !header.startsWith(PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(PREFIX.length()).trim();
        try {
            Claims claims = jwtUtil.parseToken(token);
            Long userId = jwtUtil.getUserId(claims);
            String role = jwtUtil.getRole(claims);
            Long merchantId = jwtUtil.getMerchantId(claims);
            String username = jwtUtil.getUsername(claims);

            if (userId == null || role == null) {
                writeUnauthorized(response, "登录信息不完整，请重新登录");
                return;
            }

            // 令牌版本校验：改密后 user.token_version 自增，旧 token 立即失效
            Integer tokenVersion = jwtUtil.getTokenVersion(claims);
            User user = userMapper.selectById(userId);
            if (user == null || Objects.equals(user.getIsDeleted(), 1)) {
                writeUnauthorized(response, "账号不存在或已注销，请重新登录");
                return;
            }
            int currentVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
            if (tokenVersion == null || tokenVersion != currentVersion) {
                log.info("旧 token 已被令牌版本淘汰：userId={}, tokenTv={}, currentTv={}", userId, tokenVersion, currentVersion);
                writeUnauthorized(response, "密码或登录状态已变更，请重新登录");
                return;
            }

            LoginUser loginUser = new LoginUser(userId, username, role, merchantId);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    loginUser, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            authentication.setDetails(request.getRequestURI());
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT 校验失败：{}", e.getMessage());
            writeUnauthorized(response, "登录已过期，请重新登录");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"code\":401,\"msg\":\"" + msg + "\",\"data\":null}");
    }
}
