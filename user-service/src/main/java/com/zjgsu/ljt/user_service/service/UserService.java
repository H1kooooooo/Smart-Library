package com.zjgsu.ljt.user_service.service;

import com.zjgsu.ljt.user_service.model.User;
import com.zjgsu.ljt.user_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

// 用户服务
@Service
@Transactional
public class UserService {
//    private final UserRepository userRepository;
//
//    public UserService(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }

    // 用户仓库
    @Autowired
    private UserRepository userRepository;

    // 获取所有用�?
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 根据ID获取用户
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    // 根据用户名获取用�?
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // 根据邮箱获取用户
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // 创建用户
    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())){
            throw new IllegalArgumentException("用户名已存在: " + user.getUsername());
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("邮箱已存? " + user.getEmail());
        }

        return userRepository.save(user);
    }

    // 更新用户
    public User updateUser(String id, User user) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("用户不存�? " + id);
        }
        if (userRepository.existsByUsernameAndIdNot(user.getUsername(), id)) {
            throw new IllegalArgumentException("用户名已存在: " + user.getUsername());
        }
        if (userRepository.existsByEmailAndIdNot(user.getEmail(), id)) {
            throw new IllegalArgumentException("邮箱已存�? " + user.getEmail());
        }

        user.setId(id);
        return userRepository.save(user);
    }

    // 删除用户
    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("用户不存�? " + id);
        }
        userRepository.deleteById(id);
    }

    // 判断用户是否存在
    public boolean existsById(String id) {
        return userRepository.existsById(id);
    }

    // 根据用户类型获取用户
    public List<User> getUsersByUserType(User.UserType userType) {
        return userRepository.findByUserType(userType);
    }

    // 根据激活状态获取用�?
    public List<User> getUsersByActive(Boolean active) {
        return userRepository.findByIsActive(active);
    }

    // 查找可用用户（借阅未达上限�?
    public List<User> getAvailableUsers() {
        return userRepository.findAvailableUsers();
    }

    // 根据姓名搜索用户
    public List<User> searchUsersByName(String name) {
        return userRepository.findByNameContaining(name);
    }

    // 判重检�?
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    // 根据用户名和密码验证用户
    public Optional<User> authenticateUser(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user;
        }
        return Optional.empty();
    }

    // 部分更新用户信息
    public User partialUpdateUser(String id, Map<String, Object> updates) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存�? " + id));

        // 应用更新
        updates.forEach((key, value) -> {
            switch (key) {
                case "username":
                    if (userRepository.existsByUsernameAndIdNot((String) value, id)) {
                        throw new IllegalArgumentException("用户名已存在: " + value);
                    }
                    user.setUsername((String) value);
                    break;
                case "name":
                    user.setName((String) value);
                    break;
                case "email":
                    if (userRepository.existsByEmailAndIdNot((String) value, id)) {
                        throw new IllegalArgumentException("邮箱已存�? " + value);
                    }
                    user.setEmail((String) value);
                    break;
                case "password":
                    user.setPassword((String) value);
                    break;
                case "phone":
                    user.setPhone((String) value);
                    break;
                case "userType":
                    try {
                        user.setUserType(User.UserType.valueOf(((String) value).toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException("无效的用户类�? " + value);
                    }
                    break;
                case "maxBorrowLimit":
                    user.setMaxBorrowLimit((Integer) value);
                    break;
                case "currentBorrowed":
                    user.setCurrentBorrowed((Integer) value);
                    break;
                case "currentLoans": // 兼容circulation-service中的字段�?
                    user.setCurrentBorrowed((Integer) value);
                    break;
                case "maxLoans": // 兼容circulation-service中的字段�?
                    user.setMaxBorrowLimit((Integer) value);
                    break;
                case "isActive":
                    user.setIsActive((Boolean) value);
                    break;
                default:
                    // 忽略未知字段
                    break;
            }
        });

        return userRepository.save(user);
    }
}
