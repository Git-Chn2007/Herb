package io.chn.herb.common.constant;


public final class RedisKeys {
    // freeze RedisKeys
    private RedisKeys() {}

    // 认证域
    public static final class Auth {
        private Auth() {}

        // 会话：value = JWT的jti，用于服务端可撤销
        public static final String TOKEN = "auth:token:";
        public static final String SMS_CODE = "auth:sms:code:";
        public static final String SMS_COOLING = "auth:sms:cold";
        public static final String SMS_IP_MIN = "auth:sms:ip:min";
        public static final String SMS_IP_BLACK = "auth:sms:phone:hour";
        public static final String SMS_PHONE_HOUR = "auth:sms:phone:hour";
        public static final String SMS_PHONE_DAY = "auth:sms:phone:day";
        public static final String SMS_PHONE_BLACK = "auth:sms:phone:black:";
        public static final String SMS_ERROR = "auth:sms:error:";
        public static final String PHONE_EXISTS = "auth:phone:exists:";

        public static String token (long accountId, String deviceId) {
            return TOKEN + accountId + ":" + deviceId;
        }
    }

    // 商品缓存域
    public static final class Catalog{
        private Catalog() {}

        public static final String HERB_DETAIL = "cache:herb:detail:";
        public static final String NULL_MARK = "_NULL_";

        public static String getHerbDetail(long herbId) {
            return HERB_DETAIL + herbId;
        }
    }

    // 秒杀域
    public static final class Seckill{
        private Seckill(){}

        public static final String STOCK = "seckill:stock:";
        public static final String USER_MARK = "seckill:user:";
        // 用于存储秒杀请求的执行状态：正在队列、已抢到、未抢到...
        public static final String RESULT = "seckill:result:";

        public static String stock(long activityId) {
            return STOCK + activityId;
        }

        public static String userMark(long activityId, long accountId) {
            return USER_MARK + activityId + ":" + accountId;
        }

        public static String result(String requestId) {
            return RESULT + requestId;
        }
    }

    // 会员域
    public static final class Member{
        private Member(){}

        // 记录用户每月签到的位图（bit记录）
        public static final String SIGN_BITMAP = "member:sign:";
        // 记录用户签到以及签到的次数（zset）
        public static final String SIGN_RANK = "member:sign:rank";

        // 签到位图
        public static String signBitmap(long accountId, String month) {
            return SIGN_BITMAP + accountId + ":" + month;
        }
    }

    // 消息域
    public static final class Mq{
        private Mq(){};

        // 消费幂等快速通道（最终一致性需要以唯一索引为准
        public static final String CONSUMED = "mq:consumed:";

        // 两个参数消费者名以及消息id
        public static String consumed(String consumer, String messageId) {
            return CONSUMED + consumer + ":" + messageId;
        }

    }

}
