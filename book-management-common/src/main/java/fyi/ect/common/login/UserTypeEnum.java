package fyi.ect.common.login;

import lombok.Getter;

@Getter
public enum UserTypeEnum {
    ADMIN("administrator", "系统管理员"),
    //USER("user", "默认用户组"),
    STUDENT("student", "学生");
    private final String code;
    private final String description;
    UserTypeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
