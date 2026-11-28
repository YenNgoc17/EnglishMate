package com.englishmate.backend.controller;

import com.englishmate.backend.service.AiAgentService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai/agent")
public class AgentController {
    private final AiAgentService agentService;

    public AgentController(AiAgentService agentService) {
        this.agentService = agentService;
    }

    /** Một bước của agent: nhận hội thoại, trả về lượt kế tiếp của model (văn bản hoặc yêu cầu gọi tool). */
    @PostMapping(value = "/step", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public String step(@RequestBody String body) {
        return agentService.step(body);
    }
}