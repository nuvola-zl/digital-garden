package com.garden.websocket;

import com.garden.ai.AiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
@RequiredArgsConstructor
public class AiStreamHandler extends TextWebSocketHandler {

    private final AiClient aiClient;

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String reply = aiClient.chat("你是知识花园 AI 助手，简洁回答。", message.getPayload());
        session.sendMessage(new TextMessage(reply));
    }
}
