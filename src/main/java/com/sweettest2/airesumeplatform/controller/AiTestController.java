package com.sweettest2.airesumeplatform.controller;

import com.sweettest2.airesumeplatform.common.result.Result;
import com.sweettest2.airesumeplatform.service.AiClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "AI测试（免登录）")
@RestController
@RequestMapping("/api/test/ai")
@RequiredArgsConstructor
public class AiTestController {

    private final AiClientService aiClientService;

    @Operation(summary = "测试AI对话")
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody ChatRequest req) {
        String reply = aiClientService.chat(req.getSystemPrompt(), req.getUserMessage());
        return Result.success(reply);
    }

    @Data
    public static class ChatRequest {
        private String systemPrompt = "你是一个有用的助手。";
        private String userMessage;
    }
}
