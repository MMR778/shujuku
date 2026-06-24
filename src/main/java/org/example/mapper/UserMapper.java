package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.User;

import java.util.List;

@Mapper
public interface UserMapper {

    User findByUsernameAndPasswordAndRole(@Param("username") String username,
                                          @Param("password") String password,
                                          @Param("role") String role);

    User findById(@Param("userId") Integer userId);

    User findByUsernameAndPhoneAndRole(@Param("username") String username,
                                       @Param("phone") String phone,
                                       @Param("role") String role);

    User findByUsername(@Param("username") String username);

    int insertUser(User user);

    int insertReaderProfile(@Param("readerId") Integer readerId,
                            @Param("department") String department);

    int insertLibrarianProfile(@Param("librarianId") Integer librarianId);

    int updatePassword(@Param("userId") Integer userId,
                       @Param("password") String password);

    List<String> selectDistinctDepartments();

    List<User> listUsers(@Param("role") String role,
                         @Param("keyword") String keyword);
}