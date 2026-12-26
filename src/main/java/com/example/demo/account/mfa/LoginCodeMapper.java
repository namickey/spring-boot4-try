package com.example.demo.account.mfa;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LoginCodeMapper {

    int insert(@Param("username") String username, @Param("code") String code);

    int delete(@Param("username") String username);

    int consume(@Param("username") String username, @Param("code") String code);
}
