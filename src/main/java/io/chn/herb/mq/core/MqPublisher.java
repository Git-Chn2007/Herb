package io.chn.herb.mq.core;

/**
 * 消息发布窗口
 * 业务层只依赖这个接口，不直接依赖 RabbitTemplate。
 * 好处：单元测试可以注入假实现；将来换 Kafka/RocketMQ 只改适配器；
 * 发送失败落库、traceId 注入、序列化这些“横切逻辑”也不会散落到业务代码里
 */
public interface MqPublisher {

    // 发送普通消息 能够标识交给客户端 不代表broker已经确认
    boolean publish(String exchange, String routingKey, BaseMessage message);

    // 发送延迟消息：投到延迟交换机，由延迟队列的 TTL + 死信把消息“弹回”业务交换机。
    boolean publishDelay(String exchange, String routingKey, BaseMessage message);
}
