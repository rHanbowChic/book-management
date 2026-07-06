package fyi.ect.book.service.impl;

import com.github.pagehelper.PageHelper;
import fyi.ect.book.mapper.UserMapper;
import fyi.ect.book.pojo.User;
import fyi.ect.common.login.UserTypeEnum;
import fyi.ect.book.service.UserService;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.ResponseStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public List<User> getAllUsers(int page, int size) {
        PageHelper.startPage(page, size);
        return userMapper.selectAllUsers();
    }

    @Override
    public boolean userExists(User user) {
        return userMapper.selectUserCountById(user.getId()) > 0;
    }

    @Override
    public boolean userWithThisNameExists(String name) {
        return userMapper.selectUserCountByName(name) > 0;
    }

    @Override
    public User getUserById(int id) {
        return userMapper.selectUserById(id);
    }

    @Override
    public User searchUserByName(String username) {
        return userMapper.selectUserByName(username);
    }

    @Override
    public List<User> searchUsersByNamePattern(String pattern, int page, int size) {
        PageHelper.startPage(page, size);
        return userMapper.searchUsersByName(pattern);
    }



    @Override
    public boolean saveUser(Integer operatorUid, @NotNull User user) {
        if (user.getUsername().isEmpty())
            throw new MyCustomException(ResponseStatusEnum.EMPTY_FIELD_ERROR);
        if (operatorUid != null) {
            if (user.getId() == operatorUid &&
                    (!user.isActive() || user.getUserType() != UserTypeEnum.ADMIN))
                throw new MyCustomException(ResponseStatusEnum.SAVE_USER_ERROR);
        }
        if (userExists(user)) {
            return userMapper.updateUser(user) > 0;
        }
        else {
            try {
                return userMapper.insertUser(user) > 0;
            }
            catch (DataIntegrityViolationException e) {
                // 这是重名的时候 -- ID和用户名都是Unique的
                throw new MyCustomException(ResponseStatusEnum.USER_NAME_DUPLICATE);
            }

        }

    }

    @Override
    public boolean saveUser(User user) {
        return saveUser(null, user);
    }


    @Override
    public boolean removeUser(@NotNull User user) {
        return userMapper.deleteUser(user) > 0;
    }

    @Override
    public boolean changePassword(int id, @NotNull String password) {
        if (password.length() < 8) throw new MyCustomException(ResponseStatusEnum.USER_PASSWORD_INVALID);
        String hashedPassword = passwordEncoder.encode(password);
        return userMapper.updatePasswordHashById(id, hashedPassword) > 0;
    }

    @Override
    public boolean verifyUser(String username, String password) {
        // 判断用户是否存在且合法（可登录）
        if (username.equals("") || password.equals("")) return false;
        User user = searchUserByName(username);
        // 如果passwordHash一直是null，很可能因为map-underscore-to-camel-case没有开启
        if (user == null) return false;
        if (!user.isActive()) return false;
        String storedPassword = user.getPasswordHash();
        return passwordEncoder.matches(password, storedPassword);
    }

    @Override
    public boolean registerNewUser(String username, String password) {
        if (username == null || password == null)
            throw new MyCustomException(ResponseStatusEnum.EMPTY_FIELD_ERROR);
        if (username.equals("") || password.equals(""))
            throw new MyCustomException(ResponseStatusEnum.EMPTY_FIELD_ERROR);
        if (this.userWithThisNameExists(username)) {
            throw new MyCustomException(ResponseStatusEnum.USER_ALREADY_EXISTS);
        }
        if (password.length() < 8)
            throw new MyCustomException(ResponseStatusEnum.USER_PASSWORD_INVALID);
        User newUser = new User();
        newUser.setUserType(UserTypeEnum.STUDENT);
        newUser.setActive(false);
        newUser.setUsername(username);
        String hashedPassword = passwordEncoder.encode(password);
        newUser.setPasswordHash(hashedPassword);
        boolean success = this.saveUser(newUser);
        if (success) {
            return true;
        }
        else {
            throw new MyCustomException(ResponseStatusEnum.FAILED);
        }
    }


}
