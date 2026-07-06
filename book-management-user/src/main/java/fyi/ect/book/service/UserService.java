package fyi.ect.book.service;

import fyi.ect.book.pojo.User;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface UserService {
    List<User> getAllUsers(int page, int size);

    boolean userExists(@NotNull User user);

    boolean userWithThisNameExists(@NotNull String name);

    User getUserById(int id);

    User searchUserByName(@NotNull String username);

    List<User> searchUsersByNamePattern(@NotNull String pattern, int page, int size);

    /**
     * 管理员Controller专用。如果指定了operatorUid，无法把自己设置为管理员以外的用户类型（防呆）。
     * @param operatorUid 操作者的ID
     * @param user 要修改的账户
     * @return
     */
    boolean saveUser(Integer operatorUid, @NotNull User user);

    boolean saveUser(@NotNull User user);

    boolean removeUser(@NotNull User user);

    boolean changePassword(int id, String password);

    boolean verifyUser(@NotNull String username, @NotNull String password);

    boolean registerNewUser(@NotNull String username, @NotNull String password);
}
