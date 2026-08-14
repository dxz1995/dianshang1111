package cn.tedu.microdemo.customer.user.mapper;

import cn.tedu.microdemo.customer.user.pojo.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper
 */
@Mapper
public interface UserMapper {
    int insert(User user);
    User selectByPhone(String phone);
}
