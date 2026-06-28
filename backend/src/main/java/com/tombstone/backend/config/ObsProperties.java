package com.tombstone.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/25 14:59
 * @version: 1.0
 */

@Data
@Component
@ConfigurationProperties(prefix = "huawei.obs")
public class ObsProperties {

  private String endpoint;
  private String ak;
  private String sk;
  private String bucket;
  private String baseUrl;
  private String prefix;
  /**
   * 本地下载目录，用于存储从OBS下载的文件
   */
  private String downloadDir;
}
