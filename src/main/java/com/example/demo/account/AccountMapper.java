package com.example.demo.account;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AccountMapper {

    Account findByUsername(@Param("username") String username);

    List<Account> findAll();

    int resetPassword(Account account);

    int unlock(@Param("username") String username, @Param("versionNo") Integer versionNo);

    int updatePassword(Account account);

    int updateLoginSuccess(@Param("username") String username);

    int updateFailedCount(@Param("username") String username);

    int lockout(@Param("username") String username);

    int updateMfaEnabled(Account account);
}
