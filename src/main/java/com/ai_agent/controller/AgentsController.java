package com.ai_agent.controller;

import com.ai_agent.service.agent.AgentsService;
import com.ai_agent.service.agent.AgentsService.LoopResult;
import com.ai_agent.service.memory.MemoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/agents")
public class AgentsController {

    private static final int MAX_MESSAGE_LENGTH = 10_000;
    private static final int MAX_SESSION_ID_LENGTH = 120;

    private final AgentsService agentsService;
    private final MemoryService memoryService;

    public AgentsController(AgentsService agentsService, MemoryService memoryService) {
        this.agentsService = agentsService;
        this.memoryService = memoryService;
    }

    @PostMapping("/session")
    public SessionResponse createSession() {
        return new SessionResponse(memoryService.createSession());
    }

    @GetMapping("/session/{sessionId}/messages")
    public List<Map<String, String>> getMessages(@PathVariable String sessionId) {
        if (!memoryService.sessionExists(sessionId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found");
        }
        return memoryService.loadVisibleMessages(sessionId);
    }

    @PostMapping("/chat")
    public LoopResult chat(@RequestBody ChatRequest body) {
        if (body == null || body.message() == null || body.message().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Message must be a non-empty string");
        }
        if (body.message().length() > MAX_MESSAGE_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Message exceeds maximum allowed length");
        }
        if (body.sessionId() == null || body.sessionId().isBlank()
                || body.sessionId().length() > MAX_SESSION_ID_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A valid sessionId is required");
        }
        if (!memoryService.sessionExists(body.sessionId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Session not found. Create a new session first.");
        }
        return agentsService.talk(body.message().trim(), body.sessionId());
    }

    public record ChatRequest(String message, String sessionId) {}
    public record SessionResponse(String sessionId) {}
}
