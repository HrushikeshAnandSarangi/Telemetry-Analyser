package com.hrushi.Telemetry.Analyser.controller;

import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

public class TelemetryWebSocketHandler extends TextWebSocketHandler {

    @Override
    public  void afterConnectionEstablished(WebSocketSession session) throws  Exception{
        session.sendMessage(new TextMessage("Connect to Telemetry Websocket successfully"));

    }

    @Override
    protected  void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        session.sendMessage(new TextMessage("Echo: "+message.getPayload()));
    }

}
