package com.example.kira.authservice.data.dao;


import com.example.kira.authservice.data.db.model.UserInfo;

public interface IUserDao {
    UserInfo saveUser(UserInfo userInfo);
    Boolean existsByEmail(String email);
}