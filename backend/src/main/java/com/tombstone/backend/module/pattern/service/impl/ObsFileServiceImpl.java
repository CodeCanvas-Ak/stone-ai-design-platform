package com.tombstone.backend.module.pattern.service.impl;

import com.obs.services.ObsClient;
import com.tombstone.backend.module.pattern.service.ObsFileService;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.config.ObsProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/25 15:26
 * @version: 1.0
 */


@Slf4j
@Service
@RequiredArgsConstructor
public class ObsFileServiceImpl implements ObsFileService {

  private final ObsClient obsClient;
  private final ObsProperties obsProperties;

  /**
   * 上传文件到华为云 OBS，返回可访问的 URL
   */
  @Override
  public String upload(MultipartFile file) {
    log.info("开始上传文件，文件名: {}, 大小: {} 字节", 
        file.getOriginalFilename(), file.getSize());
    
    String bucketName = obsProperties.getBucket();

    // 日期路径：tombstone/2025/11/25/
    LocalDate today = LocalDate.now();
    String datePath = today.getYear() + "/" + today.getMonthValue() + "/" + today.getDayOfMonth();

    // 原始文件名 & 后缀
    String originalFilename = file.getOriginalFilename();
    String ext = "";
    if (originalFilename != null && originalFilename.contains(".")) {
      ext = originalFilename.substring(originalFilename.lastIndexOf("."));
    }

    // 生成 UUID 文件名
    String uuid = UUID.randomUUID().toString().replace("-", "");

    // 最终对象 key：prefix/date/uuid.ext
    String prefix = obsProperties.getPrefix();
    String objectKey =
        (prefix == null || prefix.isEmpty() ? "" : prefix + "/")
            + datePath + "/" + uuid + ext;

    log.info("上传到OBS - Bucket: {}, ObjectKey: {}", bucketName, objectKey);

    try {
      // 上传到 OBS
      obsClient.putObject(bucketName, objectKey, file.getInputStream());
      log.info("文件上传成功: {}", objectKey);
    } catch (com.obs.services.exception.ObsException e) {
      log.error("OBS上传异常 - 错误码: {}, 错误消息: {}", 
          e.getErrorCode(), e.getErrorMessage(), e);
      throw new BizException(4100, "上传文件失败 (OBS错误): " + e.getErrorMessage());
    } catch (IOException e) {
      log.error("IO异常，上传文件失败: {}", e.getMessage(), e);
      throw new BizException(4100, "上传文件失败: " + e.getMessage());
    }

    // 拼接访问 URL
    String baseUrl = obsProperties.getBaseUrl();
    if (baseUrl.endsWith("/")) {
      baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
    }
    String finalUrl = baseUrl + "/" + objectKey;
    log.info("上传完成，访问URL: {}", finalUrl);
    return finalUrl;
  }

  /**
   * 从OBS下载文件到本地
   *
   * @param resourceUrl 资源的完整URL
   * @return 本地文件路径
   */
  @Override
  public String download(String resourceUrl) {
    log.info("开始下载文件，资源URL: {}", resourceUrl);
    
    String bucketName = obsProperties.getBucket();
    String downloadDir = obsProperties.getDownloadDir();
    if (downloadDir == null || downloadDir.isEmpty()) {
      downloadDir = "./downloads";
    }

    try {
      // 1. 解析 URL 获取 ObjectKey
      // 不再依赖 startsWith(baseUrl)，而是直接解析 URL 路径
      String objectKey;
      try {
        // 尝试作为标准 URL 解析
        java.net.URL url = new java.net.URL(resourceUrl);
        String path = url.getPath();
        // 去掉开头的 /
        if (path.startsWith("/")) {
          path = path.substring(1);
        }
        // URL 解码，将 %20 等转换为实际字符
        objectKey = java.net.URLDecoder.decode(path, java.nio.charset.StandardCharsets.UTF_8);
      } catch (Exception e) {
        // MalformedURLException 或 IllegalArgumentException
        log.warn("资源URL解析异常，尝试回退逻辑: {}, 错误: {}", resourceUrl, e.getMessage());
        
        String baseUrl = obsProperties.getBaseUrl();
        if (resourceUrl.startsWith(baseUrl)) {
           String tempKey = resourceUrl.substring(baseUrl.length());
           if (tempKey.startsWith("/")) {
             tempKey = tempKey.substring(1);
           }
           objectKey = tempKey;
        } else {
           // 最后的尝试：假设它是相对路径或者就是 Key
           objectKey = resourceUrl;
        }
      }
      
      log.info("提取的ObjectKey: {}", objectKey);

      // 2. 准备本地目录
      Path downloadPath = Paths.get(downloadDir);
      if (!Files.exists(downloadPath)) {
        Files.createDirectories(downloadPath);
      }

      // 3. 提取文件名
      String fileName = objectKey;
      if (objectKey.contains("/")) {
        fileName = objectKey.substring(objectKey.lastIndexOf("/") + 1);
      }
      if (fileName.isEmpty()) {
        fileName = UUID.randomUUID().toString() + ".file";
      }

      // 4. 检查本地文件
      String localFilePath = downloadDir + File.separator + fileName;
      File localFile = new File(localFilePath);
      if (localFile.exists()) {
        log.info("文件已存在，跳过下载: {}", localFilePath);
        return localFilePath;
      }

      // 5. 下载
      log.info("开始从OBS下载文件，Bucket: {}, ObjectKey: {}", bucketName, objectKey);
      com.obs.services.model.ObsObject obsObject = obsClient.getObject(bucketName, objectKey);
      
      if (obsObject == null) {
        throw new BizException(4102, "从OBS获取对象失败，对象不存在");
      }
      
      try (InputStream inputStream = obsObject.getObjectContent();
           FileOutputStream outputStream = new FileOutputStream(localFile)) {
        byte[] buffer = new byte[8192];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
          outputStream.write(buffer, 0, bytesRead);
        }
        outputStream.flush();
      }
      
      return localFilePath;

    } catch (com.obs.services.exception.ObsException e) {
      log.error("OBS下载异常: {}", e.getErrorMessage());
      throw new BizException(4102, "下载文件失败 (OBS错误): " + e.getErrorMessage());
    } catch (IOException e) {
      log.error("IO异常: {}", e.getMessage());
      throw new BizException(4100, "下载文件失败: " + e.getMessage());
    }
  }
}

