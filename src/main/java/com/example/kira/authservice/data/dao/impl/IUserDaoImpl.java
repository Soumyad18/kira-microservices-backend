package com.example.kira.authservice.data.dao.impl;

import com.example.kira.authservice.data.dao.IUserDao;
import com.example.kira.authservice.data.db.model.UserInfo;
import com.example.kira.authservice.data.db.repository.IUserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class IUserDaoImpl implements IUserDao {

    private final IUserRepository IUserRepository;

    public IUserDaoImpl(IUserRepository IUserRepository) {
        this.IUserRepository = IUserRepository;
    }

    @Override
    @Transactional
    public UserInfo saveUser(UserInfo userInfo) {
        return IUserRepository.save(userInfo);
    }

    @Override
    @Transactional(readOnly = true)
    public Boolean existsByEmail(String email) {
        return IUserRepository.existsByEmail(email);
    }
}