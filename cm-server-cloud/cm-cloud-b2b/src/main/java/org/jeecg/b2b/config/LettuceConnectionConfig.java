package org.jeecg.b2b.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

/**
 * 显式创建 LettuceConnectionFactory 和 RedissonClient。
 *
 * 问题1: Redisson 自动配置注册了 RedissonConnectionFactory 作为 RedisConnectionFactory，
 *        导致 LettuceConnectionConfiguration(@ConditionalOnMissingBean) 不再创建
 *        LettuceConnectionFactory，但 jeecg-boot-common RedisConfig 强依赖 LettuceConnectionFactory。
 *
 * 问题2: RedissonAutoConfiguration 直接调用 redisProperties.getPassword() 后设置到
 *        Redisson config，即使为空字符串也会发送 AUTH 命令，本地无密码 Redis 会拒绝。
 *        本类提前提供 RedissonClient bean(@ConditionalOnMissingBean 触发跳过自动配置)，
 *        并在密码为空时不设置 AUTH，避免连接失败。
 */
@Configuration
@EnableConfigurationProperties(RedisProperties.class)
public class LettuceConnectionConfig {

    @Primary
    @Bean(name = "lettuceConnectionFactory")
    public LettuceConnectionFactory lettuceConnectionFactory(RedisProperties redisProperties) {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(
                redisProperties.getHost(), redisProperties.getPort());
        String password = redisProperties.getPassword();
        if (password != null && !password.isEmpty()) {
            config.setPassword(RedisPassword.of(password));
        }
        config.setDatabase(redisProperties.getDatabase());
        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        factory.afterPropertiesSet();
        return factory;
    }

    @Bean(name = "redisson", destroyMethod = "shutdown")
    public RedissonClient redisson(RedisProperties redisProperties) {
        Config config = new Config();
        String address = "redis://" + redisProperties.getHost() + ":" + redisProperties.getPort();
        String password = redisProperties.getPassword();
        org.redisson.config.SingleServerConfig singleServer = config.useSingleServer()
                .setAddress(address)
                .setDatabase(redisProperties.getDatabase());
        if (password != null && !password.isEmpty()) {
            singleServer.setPassword(password);
        }
        return Redisson.create(config);
    }
}
