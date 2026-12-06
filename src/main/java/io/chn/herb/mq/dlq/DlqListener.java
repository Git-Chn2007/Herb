package io.chn.herb.mq.dlq;

/*
* 死信消费者
* 死信不能够重复执行 需要
* */

import com.rabbitmq.client.Channel;
import io.chn.herb.mq.constant.MqNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class DlqListener {

    private final DlqRecorder recorder;

    @RabbitListener(queues = MqNames.Order.DLQ)
    public void onOrderDlq(Message message, Channel channel) throws IOException {
        handle(MqNames.Order.DLQ, message, channel);
    }

    @RabbitListener(queues = MqNames.Search.DLQ)
    public void onSearchDlq(Message message, Channel channel) throws IOException {
        handle(MqNames.Search.DLQ, message, channel);
    }
    @RabbitListener(queues = MqNames.Seckill.DLQ)
    public void onSeckill(Message message, Channel channel) throws IOException {
        handle(MqNames.Seckill.DLQ, message, channel);
    }

    private void handle(String dlq, Message message, Channel channel) throws IOException {
        // 死信落库
        recorder.record(dlq, message);
        // 手动ack 不批量处理
        // TODO 处理ack异常
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }

}
