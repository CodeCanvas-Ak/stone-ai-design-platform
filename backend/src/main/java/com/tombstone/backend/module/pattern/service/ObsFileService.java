package com.tombstone.backend.module.pattern.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/25 15:33
 * @version: 1.0
 */

/**
 * OBS 文件上传服务接口
 */
public interface ObsFileService {

  String upload(MultipartFile file);

  /**
   * 从OBS下载文件到本地
   *
   * @param resourceUrl 资源的完整URL
   * @return 本地文件路径
   */
  String download(String resourceUrl);
}

