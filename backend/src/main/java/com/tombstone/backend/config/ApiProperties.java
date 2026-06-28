package com.tombstone.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "llm")
public class ApiProperties {

  private String baseUrl;

  private String chatPath;

  /**
   * Default model name for OpenAI-compatible chat API
   */
  private String model;

}
