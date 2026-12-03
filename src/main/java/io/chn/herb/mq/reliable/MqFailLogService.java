package io.chn.herb.mq.reliable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MqFailLogService {
    public void saveAsync(MqFailLogPo po) {
    }
}
