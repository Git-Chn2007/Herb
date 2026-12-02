package io.chn.herb.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

@Configuration
public class RedisScriptConfig {

    // 短信发送脚本配置
    @Bean
    public RedisScript<Long> sendSmsScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/sms_send.lua")));
        script.setResultType(Long.class);
        return script;
    }

    // 登录短信脚本配置
    @Bean
    public RedisScript<Long> loginSmsScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/sms_login.lua")));
        script.setResultType(Long.class);
        return script;
    }

    // 秒杀脚本配置
    @Bean
    public RedisScript<Long> seckillScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/seckill.lua")));
        script.setResultType(Long.class);
        return script;
    }

    // 库存脚本配置
    @Bean
    public RedisScript<Long> stockScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/stock.lua")));
        script.setResultType(Long.class);
        return script;
    }

}
