package com.tombstone.backend.module.design.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.design.dto.DesignDTO;
import com.tombstone.backend.module.design.dto.DesignUpdateDTO;
import com.tombstone.backend.module.design.entity.Design;
import com.tombstone.backend.module.design.service.DesignService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 这个类是：
 *
 * @author: eric zhang
 * @date: 2025/11/23
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/design")
@RequiredArgsConstructor
public class DesignController {

  private final DesignService designService;

  /**
   * 保存设计接口
   *
   * POST tombstone/api/design/save
   */
  @PostMapping("/save")
  public ApiResponse<Long> saveDesign(@Valid @RequestBody DesignDTO dto) {
    Long id = designService.saveDesign(dto);
    return ApiResponse.success(id);
  }

  /**
   * 删除设计
   *
   * DELETE tombstone/api/design/{id}
   */
  @DeleteMapping("/{id}")
  public ApiResponse<String> deleteDesign(@PathVariable("id") Long id) {
    designService.deleteDesign(id);
    // 按你的要求，删除成功后返回 "successfully delete"
    return ApiResponse.success("successfully delete");
  }

  /**
   * 更新设计
   *
   * PUT tombstone/api/design/update
   */
  @PutMapping("/update")
  public ApiResponse<Void> updateDesign(@Valid @RequestBody DesignUpdateDTO dto) {
    designService.updateDesign(dto);
    return ApiResponse.success();
  }

  /**
   * 根据ID查询设计
   *
   * GET tombstone/api/design/{id}
   */
  @GetMapping("/{id}")
  public ApiResponse<Design> getDesignById(@PathVariable("id") Long id) {
    Design design = designService.getDesignById(id);
    return ApiResponse.success(design);
  }

  /**
   * 获取设计列表
   *
   * GET tombstone/api/design/list
   */
  @GetMapping("/list")
  public ApiResponse<List<Design>> listDesigns(
      @RequestParam(value = "creatorId", required = false) Long creatorId,
      @RequestParam(value = "isTemplate", required = false) Boolean isTemplate,
      @RequestHeader(value = "X-User-Id", required = false) Long currentUserId
  ) {
    List<Design> designs = designService.listDesigns(creatorId, currentUserId, isTemplate);
    return ApiResponse.success(designs);
  }
}
