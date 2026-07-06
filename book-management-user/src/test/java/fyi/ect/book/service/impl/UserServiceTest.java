package fyi.ect.book.service.impl;

import fyi.ect.book.mapper.UserMapper;
import fyi.ect.book.pojo.User;
import fyi.ect.common.login.UserTypeEnum;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.ResponseStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    UserServiceImpl userService;

    @Mock
    UserMapper userMapper;

    @Test
    void testSaveUser_UserNameIsEmpty_ThrowsEmptyFieldError() {
        User user = new User(
                1,
                "",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );

        assertThrows(MyCustomException.class, () -> {
            userService.saveUser(user);
        });
    }

    @Test
    void testSaveUser_UserAlreadyExists_ReturnsTrue() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );

        when(userMapper.updateUser(user)).thenReturn(1);
        when(userMapper.selectUserCountById(1)).thenReturn(1);

        assertTrue(userService.saveUser(user));

        verify(userMapper).updateUser(user);
        verify(userMapper).selectUserCountById(1);
    }

    @Test
    void testSaveUser_UserDoesNotExist_ReturnsTrue() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );

        when(userMapper.insertUser(user)).thenReturn(1);
        when(userMapper.selectUserCountById(1)).thenReturn(0);

        assertTrue(userService.saveUser(user));

        verify(userMapper).insertUser(user);
        verify(userMapper).selectUserCountById(1);
    }

    @Test
    void testSaveUser_UserDoesNotExist_NameDuplicates_ThrowsNameDuplicateException() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );

        when(userMapper.insertUser(user)).thenThrow(DataIntegrityViolationException.class);
        when(userMapper.selectUserCountById(1)).thenReturn(0);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.saveUser(user);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.USER_NAME_DUPLICATE, status);

        verify(userMapper).insertUser(user);
        verify(userMapper).selectUserCountById(1);
    }

    @Test
    void testChangePassword_PasswordTooShort_ThrowsPasswordInvalidException() {
        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.changePassword(1, "1234567");
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.USER_PASSWORD_INVALID, status);
    }

    @Test
    void testChangePassword_HappyPath_ReturnsTrue() {
        when(userMapper.updatePasswordHashById(eq(1), any())).thenReturn(1);

        userService.changePassword(1, "12345678");

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(userMapper).updatePasswordHashById(eq(1), captor.capture());
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        assertTrue(passwordEncoder.matches("12345678", captor.getValue()));
    }

    @Test
    void testVerifyUser_HappyPath_ReturnsTrue() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );

        when(userMapper.selectUserByName("user001")).thenReturn(user);

        assertTrue(userService.verifyUser("user001", "123456"));

        verify(userMapper).selectUserByName("user001");
    }

    @Test
    void testVerifyUser_UserIsNull_ReturnsFalse() {
        when(userMapper.selectUserByName("user001")).thenReturn(null);

        assertFalse(userService.verifyUser("user001", "123456"));

        verify(userMapper).selectUserByName("user001");
    }

    @Test
    void testVerifyUser_UsernameIsEmpty_ReturnsFalse() {
        assertFalse(userService.verifyUser("", "123456"));
    }

    @Test
    void testVerifyUser_PasswordIsEmpty_ReturnsFalse() {
        assertFalse(userService.verifyUser("user001", ""));
    }

    @Test
    void testVerifyUser_UserNotActive_ReturnsFalse() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                false
        );

        when(userMapper.selectUserByName("user001")).thenReturn(user);

        assertFalse(userService.verifyUser("user001", "123456"));

        verify(userMapper).selectUserByName("user001");
    }

    @Test
    void testRegisterUser_UsernameIsNull_ThrowsEmptyFieldException() {
        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.registerNewUser(null, "12345678");
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.EMPTY_FIELD_ERROR, status);
    }

    @Test
    void testRegisterUser_PasswordIsNull_ThrowsEmptyFieldException() {
        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.registerNewUser("user001", null);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.EMPTY_FIELD_ERROR, status);
    }

    @Test
    void testRegisterUser_UsernameIsEmpty_ThrowsEmptyFieldException() {
        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.registerNewUser("", "12345678");
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.EMPTY_FIELD_ERROR, status);
    }

    @Test
    void testRegisterUser_PasswordIsEmpty_ThrowsEmptyFieldException() {
        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.registerNewUser("user001", null);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.EMPTY_FIELD_ERROR, status);
    }

    @Test
    void testRegisterUser_UserAlreadyExists_ThrowsUserAlreadyExistsException() {
        when(userMapper.selectUserCountByName("user001")).thenReturn(1);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.registerNewUser("user001", "12345678");
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.USER_ALREADY_EXISTS, status);

        verify(userMapper).selectUserCountByName("user001");
    }

    @Test
    void testRegisterUser_PasswordInvalid_ThrowsPasswordInvalidException() {
        when(userMapper.selectUserCountByName("user001")).thenReturn(0);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            userService.registerNewUser("user001", "1234567");
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.USER_PASSWORD_INVALID, status);
    }

    @Test
    void testRegisterUser_HappyPath_ReturnsTrue() {
        when(userMapper.selectUserCountByName("user001")).thenReturn(0);
        when(userMapper.insertUser(any())).thenReturn(1);

        assertTrue(userService.registerNewUser("user001", "12345678"));

        verify(userMapper).selectUserCountByName("user001");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insertUser(captor.capture());
        User user = captor.getValue();
        assertEquals("user001", user.getUsername());
        assertEquals(false, user.isActive());
        assertEquals(UserTypeEnum.STUDENT, user.getUserType());
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        assertTrue(passwordEncoder.matches("12345678", user.getPasswordHash()));
    }



}
