package com.aigateway.ai_gateway.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
public class CrashRecovery implements ApplicationRunner {

    private final AiRequestRecorder recorder;

    public CrashRecovery(AiRequestRecorder recorder) {
        this.recorder = recorder;
    }

    @Override
    public void run(ApplicationArguments args) {
        int count = recorder.failInterrupted(Instant.now());
        if (count > 0) {
            log.warn("Marked {} interrupted AI request(s) as FAILED", count);
        }
    }
}
