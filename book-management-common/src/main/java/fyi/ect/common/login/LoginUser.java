package fyi.ect.common.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    private UserTypeEnum userType;
    private boolean active;
    private int id;
}
