package com.tombstone.backend.module.user.convert;

import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.vo.LoginVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/19 14:38
 * @version: 1.0
 */

@Mapper
public interface UserConvert {

  UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

  // Entity -> LoginVO
  LoginVO toLoginVO(User user);
}
