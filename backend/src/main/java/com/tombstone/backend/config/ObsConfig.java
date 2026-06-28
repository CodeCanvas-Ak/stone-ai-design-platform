package com.tombstone.backend.config;

import com.obs.services.ObsClient;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/25 15:02
 * @version: 1.0
 */

/**
 * 华为云 OBS 客户端配置
 */
@Configuration
@RequiredArgsConstructor
public class ObsConfig {

  private final ObsProperties obsProperties;

  @Bean
  public ObsClient obsClient() {
    return new ObsClient(
        obsProperties.getAk(),
        obsProperties.getSk(),
        obsProperties.getEndpoint()
    );
  }
}

