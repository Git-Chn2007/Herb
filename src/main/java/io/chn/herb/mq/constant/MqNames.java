package io.chn.herb.mq.constant;

public class MqNames {

    // freeze
    public MqNames() {}

    // 订单域
    public static final class Order{
        // 订单业务交换机
        public static final String EXCHANGE = "herb.order.exchange";
        // 延迟交换机
        public static final String DELAY_EXCHANGE = "herb.order.delay.exchange";
        // 死信交换机
        public static final String DLX = "herb.order.dlx";

         /*订单业务相关队列*/
        // 订单创建队列
        public static final String CREATE_QUEUE = "herb.order.create.queue";
        // 订单支付队列
        public static final String PAID_QUEUE = "herb.order.paid.queue";
        // 订单取消队列
        public static final String CANCEL_QUEUE = "herb.order.cancel.queue";
        // 订单延迟队列
        public static final String DELAY_QUEUE = "herb.order.delay.queue";
        // 订单死信队列
        public static final String DLQ = "herb.order.dlq";

        /*订单业务相关路由键   以业务名称作为路由键名  方便其他业务扩展监听*/
        // 订单创建路由键
        public static final String CREATE_RK = "order.created";
        // 订单支付路由键
        public static final String PAID_RK = "order.paid";
        // 订单取消路由键
        public static final String CANCEL_RK = "order.cancelled";
        // 订单延迟路由键
        public static final String DELAY_RK = "order.delayed";

        /*死信路由键  每个业务队列一个 方便排查*/
        // 订单创建死信路由键
        public static final String CREATED_DLQ_RK = "order.created.dlq";
        // 订单支付死信路由键
        public static final String PAID_DLQ_RK = "order.paid.dlq";
        // 订单取消死信路由键
        public static final String CANCEL_DLQ_RK = "order.cancel.dlq";
        // 订单延迟死信路由键
        public static final String DELAY_DLQ_RK = "order.delay.dlq";

    }

    // 搜索域
    public static final class Search{
        // freeze
        private Search() {}

        // 数据同步交换机
        public static final String EXCHANGE = "herb.search.exchange";
        // 数据同步队列
        public static final String SYNC_QUEUE = "herb.search.sync.queue";
        // 数据同步路由键
        public static final String HERB_CHANGED_RK = "herb.changed";
        // 数据同步死信交换机
        public static final String DLX = "herb.search.dlx";
        // 数据同步死信队列
        public static final String DLQ = "herb.search.dlq";
        // 数据同步死信路由键
        public static final String DLQ_RK = "herb.changed.dlq";
    }

    //秒杀域
    public static final class Seckill {
        private Seckill() {
        }

        public static final String EXCHANGE = "herbal.seckill.exchange";
        public static final String DLX = "herbal.seckill.dlx";
        public static final String ORDER_QUEUE = "herbal.seckill.order.queue";
        public static final String DLQ = "herbal.seckill.dlq";
        public static final String ORDER_RK = "seckill.order";
        public static final String DLQ_RK = "seckill.order.dlq";
    }



}
