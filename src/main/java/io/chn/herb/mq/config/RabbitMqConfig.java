package io.chn.herb.mq.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.chn.herb.common.props.HerbalProperties;
import io.chn.herb.mq.constant.MqNames;
import io.chn.herb.mq.reliable.MqConfirmCallback;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
* RabbitMQ核心配置：消息转化器+RabbitTemplate定制+全部拓扑声明
 * 替换默认JDK序列化，消息体可读、跨语言兼容
 * 复用全局ObjectMapper，保持日期、Long转字符串等规则统一
 * 类型推断优先：不依赖__TypeId__头，避免包名/类名变更导致反序列化失败
* */
@Configuration
public class RabbitMqConfig {

    private final HerbalProperties properties;

    public RabbitMqConfig(HerbalProperties properties) {
        this.properties = properties;
    }

    /**
     * 消息转换器：json+推断类型
     * */
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        // 直接复用Spring全局ObjectMapper配置
        Jackson2JsonMessageConverter messageConverter = new Jackson2JsonMessageConverter(objectMapper);

        // 配置类型推断优先
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        messageConverter.setJavaTypeMapper(typeMapper);

        return messageConverter;
    }

    /**
    * RabbitTemplate 增量定制：
     * mandatory + confirm 回调 + return 回调
    * */
    @Bean
    public RabbitTemplateCustomizer rabbitTemplateCustomizer(MqConfirmCallback callback) {
        return rabbitTemplate -> {
            rabbitTemplate.setMandatory(true);
            rabbitTemplate.setReturnsCallback(callback);
            rabbitTemplate.setConfirmCallback(callback);
        };
    }

    /**
     * 订单域拓扑
     *
     */
    @Bean
    public TopicExchange orderExchange() {
        return ExchangeBuilder.topicExchange(MqNames.Order.EXCHANGE)
                .durable(true).build();
    }

    @Bean
    public DirectExchange orderDelayExchange() {
        return ExchangeBuilder.directExchange(MqNames.Order.DELAY_EXCHANGE)
                .durable(true).build();
    }

    @Bean
    public TopicExchange orderDlx() {
        return ExchangeBuilder.topicExchange(MqNames.Order.DLX)
                .durable(true).build();
    }

    // 业务队列统一挂死信交换机
    @Bean
    public Queue orderCreatedQueue() {
        return QueueBuilder.durable(MqNames.Order.CREATE_QUEUE)
                .deadLetterExchange(MqNames.Order.DLX)
                .deadLetterRoutingKey(MqNames.Order.CREATED_DLQ_RK)
                .build();
    }

    @Bean
    public Queue orderPaidQueue() {
        return QueueBuilder.durable(MqNames.Order.PAID_QUEUE)
                .deadLetterExchange(MqNames.Order.DLX)
                .deadLetterRoutingKey(MqNames.Order.PAID_DLQ_RK)
                .build();
    }

    @Bean
    Queue orderCancelQueue() {
        return QueueBuilder.durable(MqNames.Order.CANCEL_QUEUE)
                .deadLetterExchange(MqNames.Order.DLX)
                .deadLetterRoutingKey(MqNames.Order.CANCEL_DLQ_RK)
                .build();
    }

    // 延迟队列 处理订单超时自动取消
    @Bean
    public Queue orderDelayQueue() {
        long ttl = properties.getOrder().getTimeoutMinutes() * 60_000L;
        return QueueBuilder.durable(MqNames.Order.DELAY_QUEUE)
                .ttl((int) ttl)
                .deadLetterExchange(MqNames.Order.EXCHANGE)
                .deadLetterRoutingKey(MqNames.Order.CANCEL_DLQ_RK)
                .build();
    }

    @Bean
    public Queue orderDlq() {
        // 死信队列本身不再配置死信
        return QueueBuilder.durable(MqNames.Order.DLQ).build();
    }

    @Bean
    public Binding orderCreatedBinding() {
        return BindingBuilder.bind(orderCreatedQueue())
                .to(orderExchange())
                .with(MqNames.Order.CREATE_RK);
    }
    @Bean
    public Binding orderPaidBinding() {
        return BindingBuilder.bind(orderPaidQueue())
                .to(orderExchange())
                .with(MqNames.Order.PAID_RK);
    }

    @Bean
    public Binding orderCancelBinding() {
        return BindingBuilder.bind(orderCancelQueue())
                .to(orderExchange())
                .with(MqNames.Order.CANCEL_RK);
    }

    // 死信队列绑定 一个 DLQ 收本域所有死信 靠 x-death 头区分来源
    @Bean
    public Binding orderDlqBinding() {
        return BindingBuilder.bind(orderDlq())
                .to(orderDlx())
                .with("#");
    }

    /**
    * 搜索同步域拓扑
    * */

    @Bean
    public TopicExchange searchExchange() {
        return ExchangeBuilder.topicExchange(MqNames.Search.EXCHANGE).durable(true).build();
    }

    @Bean
    public TopicExchange searchDlx() {
        return ExchangeBuilder.topicExchange(MqNames.Search.DLX).durable(true).build();
    }

    @Bean
    public Queue searchSyncQueue() {
        return QueueBuilder.durable(MqNames.Search.SYNC_QUEUE)
                .deadLetterExchange(MqNames.Search.DLX)
                .deadLetterRoutingKey(MqNames.Search.DLQ_RK)
                .build();
    }

    @Bean
    public Queue searchDlq() {
        return QueueBuilder.durable(MqNames.Search.DLQ).build();
    }

    @Bean
    public Binding searchBinding() {
        return BindingBuilder.bind(searchSyncQueue())
                .to(searchExchange())
                .with(MqNames.Search.HERB_CHANGED_RK);
    }

    @Bean
    public Binding searchDlqBinding() {
        return BindingBuilder.bind(searchDlq()).to(searchDlx()).with("#");
    }

    /**
    * 秒杀拓扑
    * */
    @Bean
    public TopicExchange seckillExchange() {
        return ExchangeBuilder.topicExchange(MqNames.Seckill.EXCHANGE).durable(true).build();
    }

    @Bean
    public TopicExchange seckillDlx() {
        return ExchangeBuilder.topicExchange(MqNames.Seckill.DLX).durable(true).build();
    }

    @Bean
    public Queue seckillOrderQueue() {
        return QueueBuilder.durable(MqNames.Seckill.ORDER_QUEUE)
                .deadLetterExchange(MqNames.Seckill.DLX)
                .deadLetterRoutingKey(MqNames.Seckill.DLQ_RK)
                .build();
    }

    @Bean
    public Queue seckillDlq() {
        return QueueBuilder.durable(MqNames.Seckill.DLQ).build();
    }

    @Bean
    public Binding seckillOrderBinding() {
        return BindingBuilder.bind(seckillOrderQueue()).to(seckillExchange()).with(MqNames.Seckill.ORDER_RK);
    }

    @Bean
    public Binding seckillDlqBinding() {
        return BindingBuilder.bind(seckillDlq()).to(seckillDlx()).with("#");
    }

}



