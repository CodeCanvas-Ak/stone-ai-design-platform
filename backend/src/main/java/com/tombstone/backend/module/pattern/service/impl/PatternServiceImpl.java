package com.tombstone.backend.module.pattern.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.pattern.dto.PatternCreateDTO;
import com.tombstone.backend.module.pattern.dto.PatternDownloadDTO;
import com.tombstone.backend.module.pattern.dto.PatternUpdateDTO;
import com.tombstone.backend.module.pattern.entity.Pattern;
import com.tombstone.backend.module.pattern.mapper.PatternMapper;
import com.tombstone.backend.module.pattern.service.ObsFileService;
import com.tombstone.backend.module.pattern.service.PatternService;
import com.tombstone.backend.module.pattern.vo.PatternVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

import java.io.File;

/**
 * 这个类是：
 *
 * @author: eric zhang
 * @date: 2025/11/23
 * @version: 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class PatternServiceImpl implements PatternService {

  private final PatternMapper patternMapper;
  private final ObsFileService obsFileService;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long savePattern(MultipartFile file,PatternCreateDTO dto) {
    // 0. 查重：同一 createdBy + name 视为重复图案
    Long duplicateCount =
        patternMapper.selectCount(
            new LambdaQueryWrapper<Pattern>()
                .eq(Pattern::getCreatedBy, dto.getCreatedBy())
                .eq(Pattern::getName, dto.getName()));
    if (duplicateCount != null && duplicateCount > 0) {
      throw new BizException(5002, "该用户下已存在同名图案");
    }

    // 1. 上传文件到 OBS，获取访问 URL
    String imageUrl = obsFileService.upload(file);

    // 2. 组装实体
    Pattern pattern = new Pattern();
    pattern.setName(dto.getName());
    pattern.setCategory(dto.getCategory());
    pattern.setCreatedBy(dto.getCreatedBy());
    pattern.setImageUrl(imageUrl);

    int rows = patternMapper.insert(pattern);
    if (rows != 1) {
      throw new BizException(5001, "保存图案失败，请稍后重试");
    }
    return pattern.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deletePattern(Long id) {
    int rows = patternMapper.deleteById(id);
    if (rows != 1) {
      throw new BizException(4005, "要删除的图案不存在");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updatePattern(PatternUpdateDTO dto) {
    Pattern existing = patternMapper.selectById(dto.getId());
    if (existing == null) {
      throw new BizException(4006, "要更新的图案不存在");
    }

    if (dto.getName() != null) {
      existing.setName(dto.getName());
    }
    if (dto.getCategory() != null) {
      existing.setCategory(dto.getCategory());
    }

    int rows = patternMapper.updateById(existing);
    if (rows != 1) {
      throw new BizException(4007, "更新图案失败，请稍后重试");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updatePatternWithFile(MultipartFile file, PatternUpdateDTO dto) {
    Pattern existing = patternMapper.selectById(dto.getId());
    if (existing == null) {
      throw new BizException(4006, "要更新的图案不存在");
    }

    // 1. 上传新文件到 OBS，获取新的 URL
    String newImageUrl = obsFileService.upload(file);
    existing.setImageUrl(newImageUrl);

    // 2. 可选更新名称/类别
    if (dto.getName() != null) {
      existing.setName(dto.getName());
    }
    if (dto.getCategory() != null) {
      existing.setCategory(dto.getCategory());
    }

    int rows = patternMapper.updateById(existing);
    if (rows != 1) {
      throw new BizException(4007, "更新图案失败，请稍后重试");
    }
  }

  @Override
  public List<PatternVO> getPatternVOs(List<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return List.of();
    }
    List<Pattern> patterns = patternMapper.selectBatchIds(ids);
    return patterns.stream()
        .map(this::toPatternVO)
        .collect(Collectors.toList());
  }

  @Override
  public List<PatternVO> getAllPatterns() {
    List<Pattern> patterns = patternMapper.selectList(null);
    return patterns.stream()
        .map(this::toPatternVO)
        .collect(Collectors.toList());
  }

  @Override
  public PatternVO getPatternById(Long id) {
    Pattern pattern = patternMapper.selectById(id);
    if (pattern == null) {
      throw new BizException(4002, "图案不存在");
    }
    return toPatternVO(pattern);
  }

  @Override
  public List<PatternVO> getPatternsByCategory(String category) {
    List<Pattern> patterns = patternMapper.selectList(
        new LambdaQueryWrapper<Pattern>()
            .eq(Pattern::getCategory, category)
    );
    return patterns.stream()
        .map(this::toPatternVO)
        .collect(Collectors.toList());
  }

  @Override
  public String downloadResource(PatternDownloadDTO dto) {
    log.info("收到下载资源请求，PatternID: {}, ResourceURL: {}", dto.getId(), dto.getResourceUrl());
    
    String resourceUrl;

    // 如果提供了ID，则通过ID查询图案获取imageUrl
    if (dto.getId() != null) {
      log.info("通过ID查询图案: {}", dto.getId());
      Pattern pattern = patternMapper.selectById(dto.getId());
      if (pattern == null) {
        log.error("图案不存在，ID: {}", dto.getId());
        throw new BizException(4002, "图案不存在");
      }
      resourceUrl = pattern.getImageUrl();
      if (resourceUrl == null || resourceUrl.isEmpty()) {
        log.error("图案资源URL为空，ID: {}", dto.getId());
        throw new BizException(4003, "图案资源URL为空，无法下载");
      }
      log.info("从数据库获取资源URL: {}", resourceUrl);
    } else if (dto.getResourceUrl() != null && !dto.getResourceUrl().isEmpty()) {
      // 如果提供了resourceUrl，直接使用
      resourceUrl = dto.getResourceUrl();
      log.info("使用直接提供的资源URL: {}", resourceUrl);
    } else {
      log.error("既未提供ID也未提供ResourceURL");
      throw new BizException(4004, "请提供图案ID或资源URL");
    }

    // 调用ObsFileService下载资源到本地
    log.info("开始调用ObsFileService下载资源: {}", resourceUrl);
    String localFilePath = obsFileService.download(resourceUrl);
    log.info("资源下载完成，本地路径: {}", localFilePath);
    return localFilePath;
  }

  @Override
  public File getPatternFile(Long id) {
    Pattern pattern = patternMapper.selectById(id);
    if (pattern == null) {
      // Fallback: Try querying by ID using wrapper to bypass potential selectById cache/issues
      List<Pattern> matches = patternMapper.selectList(new LambdaQueryWrapper<Pattern>().eq(Pattern::getId, id));
      if (!matches.isEmpty()) {
        pattern = matches.get(0);
        log.warn("Recovered pattern using selectList for ID: {}", id);
      } else {
        // Debugging: Log why pattern is null
        log.error("Pattern not found for ID: {}. Checking existing IDs...", id);
        List<Pattern> all = patternMapper.selectList(null);
        List<Long> allIds = all.stream().map(Pattern::getId).collect(Collectors.toList());
        log.error("Existing Pattern IDs in DB: {}", allIds);
        
        throw new BizException(4002, "图案不存在");
      }
    }
    String resourceUrl = pattern.getImageUrl();
    if (resourceUrl == null || resourceUrl.isEmpty()) {
      throw new BizException(4003, "图案资源URL为空");
    }
    
    // 尝试下载（内部逻辑会处理已存在的情况）
    String localPath = obsFileService.download(resourceUrl);
    return new File(localPath);
  }

  /**
   * 将 Pattern 实体转换为 PatternVO
   */
  private PatternVO toPatternVO(Pattern pattern) {
    PatternVO vo = new PatternVO();
    vo.setId(pattern.getId());
    vo.setName(pattern.getName());
    vo.setCategory(pattern.getCategory());
    // Use proxy endpoint to avoid CORS/ACL issues with direct OBS links
    vo.setImageUrl("/tombstone/api/pattern/image/" + pattern.getId());
    vo.setCreatedBy(pattern.getCreatedBy());
    vo.setCreateTime(pattern.getCreateTime());
    return vo;
  }
}

