package org.jeecg.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.addOriginalRequestUrl;

/**
* 全局拦截器，作用所有的微服务
*
* 1.重写StripPrefix(获取真实的URL)
* 2.将现在的request，添加当前身份
* @author: scott
* @date: 2022/4/8 10:55
*/
@Slf4j
@Component
public class GlobalAccessTokenFilter implements GlobalFilter, Ordered {
    public final static String X_ACCESS_TOKEN = "X-Access-Token";
    public final static String X_GATEWAY_BASE_PATH = "X_GATEWAY_BASE_PATH";
    private static final String USER_TOKEN_KEY_PREFIX = "prefix_user_token:";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final Set<String> B2B_PUBLIC_PATHS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "/b2b/supplier/apply",
            "/b2b/store/apply",
            "/b2b/payment/callback/tonglian",
            "/b2b/payment/callback/wechat",
            "/b2b/payment/callback/alipay"
    )));

    private final ReactiveStringRedisTemplate redisTemplate;

    public GlobalAccessTokenFilter(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String scheme = exchange.getRequest().getURI().getScheme();
        String host = exchange.getRequest().getURI().getHost();
        int port = exchange.getRequest().getURI().getPort();
        //update-begin---author:chenrui ---date:20240603  for：地址中没有带端口(http/https默认)时port是-1------------
        String basePath = scheme + "://" + host;
        if (port != -1) {
            basePath += ":" + port;
        }
        //update-end---author:chenrui ---date:20240603  for：地址中没有带端口(http/https默认)时port是-1------------
        // 1. 重写StripPrefix(获取真实的URL)
        addOriginalRequestUrl(exchange, exchange.getRequest().getURI());
        String rawPath = exchange.getRequest().getURI().getRawPath();
        String newPath = "/" + Arrays.stream(StringUtils.tokenizeToStringArray(rawPath, "/")).skip(1L).collect(Collectors.joining("/"));
        ServerHttpRequest newRequest = exchange.getRequest().mutate().path(newPath).build();
        exchange.getAttributes().put(GATEWAY_REQUEST_URL_ATTR, newRequest.getURI());
        //2.将现在的request，添加当前身份
        ServerHttpRequest mutableReq = exchange.getRequest().mutate().header("Authorization-UserName", "").header(X_GATEWAY_BASE_PATH,basePath).build();
        ServerWebExchange mutableExchange = exchange.mutate().request(mutableReq).build();
        String path = rawPath;
        if (!requiresB2bToken(exchange.getRequest())) {
            return chain.filter(mutableExchange);
        }
        String token = resolveToken(exchange.getRequest());
        if (!StringUtils.hasText(token)) {
            return unauthorized(exchange, "未登录或Token为空");
        }
        return redisTemplate.opsForValue().get(USER_TOKEN_KEY_PREFIX + token)
                .flatMap(cacheToken -> StringUtils.hasText(cacheToken)
                        ? chain.filter(mutableExchange)
                        : unauthorized(exchange, "Token无效或已过期"))
                .switchIfEmpty(unauthorized(exchange, "Token无效或已过期"))
                .onErrorResume(e -> {
                    log.error("Gateway校验B2B Token异常，path={}", path, e);
                    return unauthorized(exchange, "Token校验失败");
                });
    }

    private boolean requiresB2bToken(ServerHttpRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethodValue())) {
            return false;
        }
        String path = request.getURI().getRawPath();
        return path != null && path.startsWith("/b2b/") && !B2B_PUBLIC_PATHS.contains(path);
    }

    private String resolveToken(ServerHttpRequest request) {
        String token = request.getHeaders().getFirst(X_ACCESS_TOKEN);
        if (StringUtils.hasText(token)) {
            return token;
        }
        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authorization) && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"success\":false,\"code\":401,\"message\":\"" + message + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return 0;
    }

}
