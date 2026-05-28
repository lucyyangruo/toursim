package org.jeecg.filter;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalAccessTokenFilterTest {

    @Test
    void publicB2bApplyPathBypassesTokenValidation() {
        ReactiveStringRedisTemplate redisTemplate = mock(ReactiveStringRedisTemplate.class);
        GlobalAccessTokenFilter filter = new GlobalAccessTokenFilter(redisTemplate);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/b2b/supplier/apply").build());
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = chain(exchange1 -> {
            chainCalled.set(true);
            return Mono.empty();
        });

        filter.filter(exchange, chain).block();

        assert chainCalled.get();
    }

    @Test
    void protectedB2bPathRejectsMissingToken() {
        ReactiveStringRedisTemplate redisTemplate = mock(ReactiveStringRedisTemplate.class);
        GlobalAccessTokenFilter filter = new GlobalAccessTokenFilter(redisTemplate);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/b2b/catalog/list").build());

        filter.filter(exchange, chain(exchange1 -> Mono.empty())).block();

        assert exchange.getResponse().getStatusCode() == HttpStatus.UNAUTHORIZED;
    }

    @Test
    void protectedB2bPathAllowsCachedToken() {
        ReactiveStringRedisTemplate redisTemplate = mock(ReactiveStringRedisTemplate.class);
        ReactiveValueOperations<String, String> ops = mock(ReactiveValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(ops);
        when(ops.get("prefix_user_token:valid-token")).thenReturn(Mono.just("valid-token"));
        GlobalAccessTokenFilter filter = new GlobalAccessTokenFilter(redisTemplate);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/b2b/catalog/list")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                        .build());
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = chain(exchange1 -> {
            chainCalled.set(true);
            return Mono.empty();
        });

        filter.filter(exchange, chain).block();

        assert chainCalled.get();
    }

    private GatewayFilterChain chain(GatewayFilterChain chain) {
        return chain;
    }
}
