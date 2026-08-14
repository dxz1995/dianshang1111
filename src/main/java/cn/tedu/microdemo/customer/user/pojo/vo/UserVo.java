package cn.tedu.microdemo.customer.user.pojo.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户信息 VO — 脱敏返回，不包含密码
 */
@Data
public class UserVo {
    private Long id;
    private String phone;
    private String nickname;
    private Integer status;
    private LocalDateTime createdAt;
}
