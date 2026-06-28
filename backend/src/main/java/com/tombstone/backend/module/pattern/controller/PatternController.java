package com.tombstone.backend.module.pattern.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.pattern.dto.PatternCreateDTO;
import com.tombstone.backend.module.pattern.dto.PatternDownloadDTO;
import com.tombstone.backend.module.pattern.dto.PatternUpdateDTO;
import com.tombstone.backend.module.pattern.service.PatternService;
import com.tombstone.backend.module.pattern.vo.PatternVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLConnection;
import java.nio.file.Files;

/**
 * 这个类是：
 *
 * @author: eric zhang
 * @date: 2025/11/23
 * @version: 1.0
 */
@Slf4j
@RestController
@RequestMapping("/tombstone/api/pattern")
@RequiredArgsConstructor
public class PatternController {

  private final PatternService patternService;

  /**
   * 保存图案接口
   *
   * POST tombstone/api/pattern/save
   */
  @PostMapping(
      value = "/save",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  )
  public ApiResponse<String> savePattern(
      @RequestPart("file") MultipartFile file,
      @ModelAttribute PatternCreateDTO dto,
      @RequestHeader(value = "X-User-Id", required = false) Long xUserId
  ) {
    // Fallback: use X-User-Id from header if createdBy is missing in body
    if (dto.getCreatedBy() == null && xUserId != null) {
        dto.setCreatedBy(xUserId);
    }
    
    log.info("Received pattern upload request: name={}, category={}, createdBy={}, fileSize={}", 
        dto.getName(), dto.getCategory(), dto.getCreatedBy(), file.getSize());
    
    if (dto.getCreatedBy() == null) {
        return ApiResponse.error(4000, "无法获取用户信息，请重新登录");
    }

    Long id = patternService.savePattern(file, dto);
    log.info("Pattern saved successfully, id={}", id);
    return ApiResponse.success(String.valueOf(id));
  }

  /**
   * 获取所有图案列表接口
   *
   * GET tombstone/api/pattern/list
   */
  @GetMapping("/list")
  public ApiResponse<List<PatternVO>> getAllPatterns() {
    List<PatternVO> patterns = patternService.getAllPatterns();
    return ApiResponse.success(patterns);
  }

  /**
   * 根据ID获取图案接口
   *
   * GET tombstone/api/pattern/{id}
   */
  @GetMapping("/{id}")
  public ApiResponse<PatternVO> getPatternById(@PathVariable Long id) {
    PatternVO pattern = patternService.getPatternById(id);
    return ApiResponse.success(pattern);
  }

  /**
   * 根据类别获取图案列表接口
   *
   * GET tombstone/api/pattern/category?category=xxx
   */
  @GetMapping("/category")
  public ApiResponse<List<PatternVO>> getPatternsByCategory(@RequestParam String category) {
    List<PatternVO> patterns = patternService.getPatternsByCategory(category);
    return ApiResponse.success(patterns);
  }

  /**
   * 下载资源到本地接口
   *
   * POST tombstone/api/pattern/download
   */
  @PostMapping("/download")
  public ApiResponse<String> downloadResource(@RequestBody PatternDownloadDTO dto) {
    String localFilePath = patternService.downloadResource(dto);
    return ApiResponse.success(localFilePath);
  }

  /**
   * 删除图案
   *
   * DELETE tombstone/api/pattern/{id}
   */
  @DeleteMapping("/{id}")
  public ApiResponse<String> deletePattern(@PathVariable Long id) {
    patternService.deletePattern(id);
    return ApiResponse.success("successfully delete");
  }

  /**
   * 更新图案（不改文件，只改名称/类别等元数据）
   *
   * PUT tombstone/api/pattern/update
   */
  @PutMapping("/update")
  public ApiResponse<Void> updatePattern(@RequestBody PatternUpdateDTO dto) {
    patternService.updatePattern(dto);
    return ApiResponse.success();
  }

  /**
   * 更新图案并同步更新文件/图片
   *
   * POST tombstone/api/pattern/update-with-file
   * 表单字段：
   * - file: 新的图片文件
   * - id: 图案ID（必须）
   * - name / category: 可选，若提供则一并更新
   */
  @PostMapping(
      value = "/update-with-file",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  )
  public ApiResponse<Void> updatePatternWithFile(
      @RequestPart("file") MultipartFile file,
      @ModelAttribute PatternUpdateDTO dto
  ) {
    patternService.updatePatternWithFile(file, dto);
    return ApiResponse.success();
  }

  /**
   * 代理获取图案图片接口（解决CORS问题）
   *
   * GET tombstone/api/pattern/image/{id}
   */
  @GetMapping("/image/{id}")
  public void getPatternImage(@PathVariable Long id, HttpServletRequest request, HttpServletResponse response) {
    log.info("Requesting pattern image for ID: {}", id);
    try {
      File file = patternService.getPatternFile(id);
      log.info("Resolved file path: {}, exists: {}", file.getAbsolutePath(), file.exists());
      
      if (!file.exists()) {
        log.warn("File not found for ID: {}", id);
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        return;
      }

      long lastModified = file.lastModified();
      long contentLength = file.length();
      String etag = "W/\"" + lastModified + "-" + contentLength + "\"";
      response.setHeader("ETag", etag);
      if (lastModified > 0) {
        response.setDateHeader("Last-Modified", lastModified);
      }
      response.setHeader("Cache-Control", "public, max-age=2592000");

      String ifNoneMatch = request.getHeader("If-None-Match");
      if (ifNoneMatch != null && ifNoneMatch.contains(etag)) {
        response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
        return;
      }
      long ifModifiedSince = request.getDateHeader("If-Modified-Since");
      if (ifModifiedSince != -1 && lastModified > 0 && lastModified / 1000 <= ifModifiedSince / 1000) {
        response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
        return;
      }

      // 设置响应头
      String mimeType = Files.probeContentType(file.toPath());
      if (mimeType == null) {
        mimeType = URLConnection.guessContentTypeFromName(file.getName());
      }
      if (mimeType == null) {
        mimeType = "image/jpeg";
      }
      response.setContentType(mimeType);
      response.setContentLengthLong(contentLength);
      // Remove Content-Disposition to avoid encoding issues and because it's not strictly needed for src
      // response.setHeader("Content-Disposition", "inline; filename=\"" + file.getName() + "\"");

      // 写入响应流
      try (FileInputStream in = new FileInputStream(file);
           OutputStream out = response.getOutputStream()) {
        byte[] buffer = new byte[8192];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
          out.write(buffer, 0, bytesRead);
        }
      }
    } catch (Exception e) {
      log.error("获取图案图片失败, ID: " + id, e);
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }
}
