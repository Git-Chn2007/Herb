package io.chn.herb.common.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "herb")
public class HerbalProperties {
    private Jwt jwt = new Jwt();
    private Sms sms = new Sms();
    private Search search = new Search();
    private Mq mq = new Mq();
    private Order order = new Order();

    @Data
    public static class Jwt{
        private String secret;
        private String issuer = "herb-shop";
        private long ttlSeconds = 7200;
        private String deviceHeader = "X-Device-Id";
    }

    @Data
    public static class Sms{
        private int codeExpireSeconds = 300;
        private int ipLimitPerMinute = 10;
        private int phoneLimitPerHour = 5;
        private int phoneLimitPerDay = 10;
        private boolean debugReturnCode = true;
    }

    @Data
    public static class Search{
        private String provider = "es";
        private String url = "http://localhost:9200";
        private String index = "herb_v1";
        private int connectTimeoutMs = 2000;
        private int readTimeoutMs = 5000;
        private boolean fallbackToDb = true;
    }

    @Data
    public static class Mq{
        private boolean enabled = true;
        private Resend resend = new Resend();
        @Data
        public static class Resend{
            private boolean enabled = true;
            private long intervalMs = 30_000;
            private int maxRetry = 5;
        }
    }

    @Data
    public static class Order{
        /** 未支付超时时间（分钟），决定延迟队列的 x-message-ttl */
        private int timeoutMinutes = 30;
        /** 每个账号单次下单最大行数，防止恶意大单 */
        private int maxItems = 20;
    }
}
