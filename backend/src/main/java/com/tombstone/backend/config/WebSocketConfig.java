package com.tombstone.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket配置类
 *
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    // 启用简单的消息代理，用于向订阅了特定目标的客户端发送消息
    registry.enableSimpleBroker("/topic", "/queue");
    // 设置客户端发送消息的前缀
    registry.setApplicationDestinationPrefixes("/app");
    // 设置用户目标前缀（用于点对点消息）
    registry.setUserDestinationPrefix("/user");
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    // 注册STOMP端点，客户端通过这个端点连接
    registry.addEndpoint("/ws")
            .setAllowedOrigins("http://localhost:5173") // 前端开发端口
            .withSockJS(); // 启用SockJS支持，提供降级支持
  }
}