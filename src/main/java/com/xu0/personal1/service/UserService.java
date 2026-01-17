package com.xu0.personal1.service;

import com.xu0.personal1.dao.UserDao;
import com.xu0.personal1.domain.User;
import com.xu0.personal1.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Transactional(readOnly = true)
    public User requireUserByUsername(String username) {
        User user = userDao.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + username);
        }
        return user;
    }
}
