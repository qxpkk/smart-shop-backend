package com.shop.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.entity.User;
import com.shop.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 校验 Authorization: Bearer xxx，并将用户 ID 写入请求上下文。
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final UserMapper userMapper;

    /** 校验 Bearer Token，并将用户 ID 放入本次请求上下文。 */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            writeUnauthorized(response, "请先登录");
            return false;
        }

        JwtUtil.TokenUser tokenUser = jwtUtil.parseUser(authorization.substring(7));
        if (tokenUser == null) {
            writeUnauthorized(response, "登录状态已失效，请重新登录");
            return false;
        }

        String role = tokenUser.role();
        if (!StringUtils.hasText(role)) {
            // 兼容升级前签发、尚未过期的旧 token，实时补充最新角色。
            User user = userMapper.findById(tokenUser.userId());
            if (user == null) {
                writeUnauthorized(response, "用户不存在，请重新登录");
                return false;
            }
            role = user.getRole();
        }

        UserContext.setUserId(tokenUser.userId());
        UserContext.setRole(role);
        return true;
    }

    /** 无论请求成功与否，都在结束后清理用户上下文。 */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception exception) {
        UserContext.clear();
    }

    /** 输出符合统一返回体格式的 401 响应。 */
    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.failure(401, message));
    }
}
