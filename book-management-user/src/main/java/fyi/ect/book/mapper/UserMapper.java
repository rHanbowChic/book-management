package fyi.ect.book.mapper;

import fyi.ect.book.pojo.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface UserMapper {
    @Select("select * from users")
    List<User> selectAllUsers();

    @Select("select * from users where id = #{id}")
    User selectUserById(@Param("id") Integer id);

    @Select("select COUNT(*) from users where id = #{id}")
    int selectUserCountById(@Param("id") Integer id);

    @Select("select * from users where username = #{username}")
    User selectUserByName(@Param("username") String username);

    @Select("select COUNT(*) from users where username = #{username}")
    int selectUserCountByName(@Param("username") String username);

    @Select("select * from users where username like CONCAT('%', #{name}, '%')")
    List<User> searchUsersByName(@Param("name") String name);

    @Insert("insert into users (username, password_hash, user_type, active) " +
            "values(#{username}, #{passwordHash}, #{userType}, #{active})")
    int insertUser(User user);

    @Update("update users set username=#{username}, password_hash=#{passwordHash}," +
            "user_type=#{userType}, active=#{active} where id = #{id}")
    int updateUser(User user);

    @Delete("delete from users where id = #{id}")
    int deleteUser(User user);

    @Select("select COUNT(*) from users where username = #{username} and password_hash = #{passwordHash}")
    int selectUserAndPasswordHash(@Param("username") String username, @Param("passwordHash") String passwordHash);

    @Update("update users set password_hash=#{passwordHash} where id = #{id}")
    int updatePasswordHashById(@Param("id") int id, @Param("passwordHash") String passwordHash);

}
