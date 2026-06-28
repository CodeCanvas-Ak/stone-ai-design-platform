package com.tombstone.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 聊天服务配置属性
 *
 * @author: song sing
 * @date: 2026/1/6
 * @version: 1.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "chat")
public class ChatProperties {

  /**
   * 外部聊天API的基础URL
   */
  private String baseUrl = "http://127.0.0.1:9000";

  /**
   * 聊天API的路径
   */
  private String chatPath = "/v1/chat";

  /**
   * 获取完整的聊天API URL
   *
   * @return 完整的URL
   */
  public String getChatApiUrl() {
    return baseUrl + chatPath;
  }
}



