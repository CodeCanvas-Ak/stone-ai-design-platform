package com.tombstone.backend.module.chat.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.config.ChatProperties;
import com.tombstone.backend.module.chat.dto.ChatRequestDTO;
import com.tombstone.backend.module.chat.service.ChatService;
import com.tombstone.backend.module.chat.vo.ChatResponseVO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 聊天服务实现类
 *
 * @author: song sing
 * @date: 2026/1/6 13:51
 * @version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

  private final RestTemplate restTemplate;
  private final ObjectMapper objectMapper;
  private final ChatProperties chatProperties;

  private static final int MAX_LOG_TEXT_LENGTH = 200; // 日志中文本最大长度

  @Override
  public ChatResponseVO sendMessage(ChatRequestDTO dto) {
    String requestText = dto.getText();
    String logText = truncateText(requestText);
    log.info("收到聊天请求: text={}", logText);

    try {
      // 1. 封装消息为JSON结构
      Map<String, String> requestBody = new HashMap<>();
      requestBody.put("text", requestText);

      // 2. 设置请求头
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      // 3. 创建请求实体
      HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

      // 4. 发送请求到外部API
      String chatApiUrl = chatProperties.getChatApiUrl();
      log.info("发送请求到: {}", chatApiUrl);
      ResponseEntity<String> responseEntity;
      try {
        responseEntity = restTemplate.exchange(
            chatApiUrl,
            HttpMethod.POST,
            requestEntity,
            String.class
        );
      } catch (HttpClientErrorException e) {
        log.error("外部API客户端错误: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
        throw new BizException(5001, "外部聊天服务客户端错误: " + e.getStatusCode());
      } catch (HttpServerErrorException e) {
        log.error("外部API服务端错误: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
        throw new BizException(5001, "外部聊天服务暂时不可用，请稍后重试");
      } catch (RestClientException e) {
        log.error("调用外部API失败: url={}", chatApiUrl, e);
        throw new BizException(5001, "无法连接到聊天服务，请检查服务是否正常运行");
      }

      // 5. 检查HTTP状态码
      HttpStatusCode statusCode = responseEntity.getStatusCode();
      if (statusCode.value() < 200 || statusCode.value() >= 300) {
        log.error("外部API返回非成功状态码: status={}", statusCode);
        throw new BizException(5001, "外部聊天服务返回错误: " + statusCode);
      }

      // 6. 解析返回的JSON消息
      String responseBody = responseEntity.getBody();
      if (responseBody == null || responseBody.isEmpty()) {
        log.error("外部API返回空响应");
        throw new BizException(5001, "外部聊天服务返回空响应");
      }

      // 只记录响应摘要，避免日志过长
      String responseLog = truncateText(responseBody);
      log.info("收到外部API响应: status={}, body={}", statusCode, responseLog);

      // 7. 解析JSON，提取text字段
      JsonNode jsonNode;
      try {
        jsonNode = objectMapper.readTree(responseBody);
      } catch (JsonProcessingException e) {
        log.error("解析外部API响应JSON失败: responseBody={}", responseLog, e);
        throw new BizException(5001, "外部聊天服务返回格式错误");
      }

      if (!jsonNode.has("text")) {
        log.error("外部API响应中未找到text字段: responseBody={}", responseLog);
        throw new BizException(5001, "外部聊天服务响应格式不正确");
      }

      String text = jsonNode.get("text").asText();
      if (text == null || text.isEmpty()) {
        log.warn("外部API返回的text字段为空");
        text = ""; // 允许空文本，由前端处理
      }

      // 8. 封装响应VO
      ChatResponseVO responseVO = new ChatResponseVO();
      responseVO.setText(text);

      String responseTextLog = truncateText(text);
      log.info("聊天消息处理成功: responseTextLength={}, preview={}", text.length(), responseTextLog);
      return responseVO;

    } catch (BizException e) {
      // 业务异常直接抛出
      throw e;
    } catch (Exception e) {
      log.error("处理聊天消息失败", e);
      throw new BizException(5001, "处理聊天消息失败: " + e.getMessage());
    }
  }

  /**
   * 截断文本用于日志记录，避免日志过长
   *
   * @param text 原始文本
   * @return 截断后的文本
   */
  private String truncateText(String text) {
    if (text == null) {
      return "null";
    }
    if (text.length() <= MAX_LOG_TEXT_LENGTH) {
      return text;
    }
    return text.substring(0, MAX_LOG_TEXT_LENGTH) + "...(已截断，总长度: " + text.length() + ")";
  }
}
