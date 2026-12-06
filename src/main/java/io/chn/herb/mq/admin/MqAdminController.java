package io.chn.herb.mq.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.chn.herb.common.PageResult;
import io.chn.herb.common.Result;
import io.chn.herb.common.context.UserContext;
import io.chn.herb.mq.dlq.MqDeadLetterMapper;
import io.chn.herb.mq.dlq.MqDeadLetterPO;
import io.chn.herb.mq.reliable.MqFailLogMapper;
import io.chn.herb.mq.reliable.MqFailLogPo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

/**
* MQ 运维窗口 查看失败消息、死信、支持人工重放
* */
@Slf4j
@RestController
@RequestMapping("/api/admin/mq")
@RequiredArgsConstructor
public class MqAdminController {
    private final MqFailLogMapper failLogMapper;
    private final MqDeadLetterMapper deadLetterMapper;
    private final RabbitTemplate rabbitTemplate;

    // 查询失败消息
    @GetMapping("/fail-logs")
    public Result<PageResult<MqFailLogPo>> failLogs(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "20") long size) {
        UserContext.requireAdmin();
        // 构建分页对象
        Page<MqFailLogPo> pageParam = new Page<>(page, size);
        // 执行分页查询
        Page<MqFailLogPo> result = failLogMapper.selectPage(pageParam, Wrappers.<MqFailLogPo>lambdaQuery()
                .orderByDesc(MqFailLogPo::getId));

        return Result.success(PageResult.of(result.getTotal(), result.getPages(), result.getSize(), result.getRecords()));
    }

    // 查询死信消息
    @GetMapping("/dead-letters")
    public Result<PageResult<MqDeadLetterPO>> deadLetters(@RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "20") long size) {
        UserContext.requireAdmin();
        // 构建分页对象
        Page<MqDeadLetterPO> pageParam = new Page<>(page, size);
        // 执行分页查询
        Page<MqDeadLetterPO> result = deadLetterMapper.selectPage(pageParam, Wrappers.<MqDeadLetterPO>lambdaQuery()
                .orderByDesc(MqDeadLetterPO::getId));

        return Result.success(PageResult.of(result.getTotal(), result.getPages(), result.getSize(), result.getRecords()));
    }

    /**
    * 人工重放死信消息
    * */

    @PostMapping("/dead-letters/{id}/replay")
    public Result<Void> replay(@PathVariable Long id) {
        UserContext.requireAdmin();
        MqDeadLetterPO po = deadLetterMapper.selectById(id);
        if (po == null) {
            return Result.error(40400, "死信消息不存在");
        }
        // 幂等校验
        if (po.getReplayStatus() != null && po.getReplayStatus() == 1) {
            return Result.error(40001, "死信消息已重放过");
        }
        // 基础参数合法校验
        if (po.getExchangeName() == null || po.getRoutingKey() == null || po.getMessageBody() == null) {
            return Result.error(40002, "死信消息参数不合法");
        }

        try {
            // 重新构建消息
            MessageProperties properties = new MessageProperties();
            properties.setMessageId(po.getMessageId());
            properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            properties.setContentEncoding(StandardCharsets.UTF_8.name());

            properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);

            properties.setHeader("x-biz-type", po.getBizType());
            properties.setHeader("x-biz-key", po.getBizKey());
            properties.setHeader("x-trace-id", po.getTraceId());
            // 标记为人工重放，和自动重试区分开，方便排查
            properties.setHeader("x-replay", true);
            properties.setHeader("x-replay-source", "admin_manual");

            Message message = new Message(po.getMessageBody().getBytes(StandardCharsets.UTF_8), properties);
            rabbitTemplate.send(po.getExchangeName(), po.getRoutingKey(), message);
            deadLetterMapper.updateReplayStatus(id, 1);
            log.info("【死信人工重放成功】id={}, messageId={}, exchange={}, rk={}, operator={}",
                    id, po.getMessageId(), po.getExchangeName(), po.getRoutingKey(),
                    UserContext.get().accountId());
            return Result.success();
        } catch (Exception e) {
            // 7. 发送失败：打错误日志，不更新状态，返回前端失败提示
            log.error("【死信人工重放失败】id={}, messageId={}", id, po.getMessageId(), e);
            return Result.error(50001, "重放失败：" + e.getMessage());
        }

    }

}
