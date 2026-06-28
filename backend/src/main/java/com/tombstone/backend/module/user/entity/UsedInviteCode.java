package com.tombstone.backend.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 已使用的邀请码记录
 * 用于防止邀请码被重复使用（重放攻击）
 */
@Data
@TableName("used_invite_code")
public class UsedInviteCode {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 邀请码的唯一标识（通常是 Base64 部分）
     */
    private String code;

    /**
     * 使用者ID
     */
    private Long userId;

    /**
     * 使用时间
     */
    private LocalDateTime usedTime;
}
