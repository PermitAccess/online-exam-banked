package com.exam.gateway.filter;

import com.exam.common.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关全局权限过滤器
 */
@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    // 白名单路径：不需要登录就能访问的接口
    private static final String[] WHITE_LIST = {"/api/user/login", "/api/user/register"};

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 【新增修复】放行浏览器发出的 OPTIONS 预检请求
        // 跨域请求时浏览器会先发一个不带 Token 的 OPTIONS 请求，如果不放行，会导致 401 报错
        if (request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        // 1. 判断是否在白名单中（登录、注册接口放行）
        for (String whitePath : WHITE_LIST) {
            if (path.contains(whitePath)) {
                return chain.filter(exchange);
            }
        }

        // 2. 获取请求头中的 Authorization
        String token = request.getHeaders().getFirst("Authorization");

        // 3. 校验 Token 格式（必须以 Bearer 开头）
        if (!StringUtils.hasText(token) || !token.startsWith("Bearer ")) {
            log.warn("未发现有效Token或格式错误，拦截路径: {}", path);
            return unAuthorizedResponse(exchange, "未登录或Token格式错误");
        }

        try {
            // 4. 提取真实的 JWT 字符串并解析校验
            String actualToken = token.substring(7);
            Claims claims = JwtUtils.parseToken(actualToken);

            // 5. 将用户信息写入请求头，转发给下游微服务
            Object userId = claims.get("userId");
            Object username = claims.get("username");
            Object role = claims.get("role");

            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id", userId != null ? userId.toString() : "")
                    .header("X-Username", username != null ? username.toString() : "")
                    .header("X-Role", role != null ? role.toString() : "")
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());
        } catch (Exception e) {
        log.error("Token解析失败，具体原因: ", e);
        return unAuthorizedResponse(exchange, "登录已过期或Token无效");
        }
    }

    /**
     * 构建未授权（401）的返回响应
     */
    private Mono<Void> unAuthorizedResponse(ServerWebExchange exchange, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        // 设置响应头为 JSON 格式
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1; // 优先级最高，确保在其他逻辑前执行权限检查
    }
}