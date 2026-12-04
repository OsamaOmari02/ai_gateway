package com.aigateway.ai_gateway.ai;

import com.aigateway.ai_gateway.conversation.ConversationRecorder;
import com.aigateway.ai_gateway.file.StoredFileRecorder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
public class CrashRecovery implements ApplicationRunner {

    private final AiRequestRecorder aiRequestRecorder;
    private final ConversationRecorder conversationRecorder;
    private final StoredFileRecorder fileRecorder;

    public CrashRecovery(AiRequestRecorder aiRequestRecorder, ConversationRecorder conversationRecorder, StoredFileRecorder fileRecorder) {
        this.aiRequestRecorder = aiRequestRecorder;
        this.conversationRecorder = conversationRecorder;
        this.fileRecorder = fileRecorder;
    }

    @Override
    public void run(ApplicationArguments args) {
        int count = aiRequestRecorder.failInterrupted(Instant.now())
                + conversationRecorder.failInterrupted()
                + fileRecorder.failInterrupted();
        if (count > 0) {
            log.warn("Marked {} interrupted item(s) as FAILED", count);
        }
    }

}
