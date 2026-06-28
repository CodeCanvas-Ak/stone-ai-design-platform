package com.tombstone.backend.module.pattern.service;

import com.tombstone.backend.module.pattern.dto.PatternCreateDTO;
import com.tombstone.backend.module.pattern.dto.PatternDownloadDTO;
import com.tombstone.backend.module.pattern.dto.PatternUpdateDTO;
import com.tombstone.backend.module.pattern.vo.PatternVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 这个类是：
 *
 * @author: eric zhang
 * @date: 2025/11/23
 * @version: 1.0
 */

public interface PatternService {

  /**
   * 保存图案
   *
   * @param dto 前端传来的图案数据
   * @return 新创建的图案ID
   */
  Long savePattern(MultipartFile file, PatternCreateDTO dto);

  /**
   * 删除图案
   *
   * @param id 图案ID
   */
  void deletePattern(Long id);

  /**
   * 更新图案（不涉及文件本身，只改基础信息）
   *
   * @param dto 更新数据
   */
  void updatePattern(PatternUpdateDTO dto);

  /**
   * 更新图案并同时更新文件/图片
   *
   * @param file 新文件
   * @param dto  更新数据（至少包含ID，可选名称/类别）
   */
  void updatePatternWithFile(MultipartFile file, PatternUpdateDTO dto);

  /**
   * 获取图案VO列表
   * @param ids 图案ID列表
   * @return 图案VO列表
   */
  List<PatternVO> getPatternVOs(List<Long> ids);

  /**
   * 获取所有图案列表
   *
   * @return 图案列表
   */
  List<PatternVO> getAllPatterns();

  /**
   * 根据ID获取图案
   *
   * @param id 图案ID
   * @return 图案信息
   */
  PatternVO getPatternById(Long id);

  /**
   * 根据类别获取图案列表
   *
   * @param category 类别
   * @return 图案列表
   */
  List<PatternVO> getPatternsByCategory(String category);

  /**
   * 下载资源到本地
   *
   * @param dto 下载请求DTO，包含图案ID或资源URL
   * @return 本地文件路径
   */
  String downloadResource(PatternDownloadDTO dto);

  /**
   * 获取图案的本地文件（如果不存在则下载）
   *
   * @param id 图案ID
   * @return 本地文件对象
   */
  java.io.File getPatternFile(Long id);
}

