package fyi.ect.book.auth.model;

import fyi.ect.common.login.UserTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckUserDTO {
    private boolean loggedIn;
    private UserTypeEnum userType;
    private boolean active;
}
