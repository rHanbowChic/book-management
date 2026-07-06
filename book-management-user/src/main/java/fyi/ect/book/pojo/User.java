package fyi.ect.book.pojo;

import fyi.ect.common.login.UserTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户")
public class User {
    @Schema(description = "用户ID")
    private int id;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "密码 Hash")
    private String passwordHash;
    @Schema(description = "用户类型")
    private UserTypeEnum userType;
    @Schema(description = "可用性")
    private boolean active;
}
