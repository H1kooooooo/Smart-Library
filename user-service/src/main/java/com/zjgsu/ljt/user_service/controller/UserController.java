package com.zjgsu.ljt.user_service.controller;

import com.zjgsu.ljt.user_service.common.ApiResponse;
import com.zjgsu.ljt.user_service.model.User;
import com.zjgsu.ljt.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    String containerName = System.getenv("CONTAINER_NAME");
    String externalPort = System.getenv("EXTERNAL_PORT");

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String name) {

        // 如果提供了用户名参数，按用户名查询
        if (username != null && !username.trim().isEmpty()) {
            Optional<User> user = userService.getUserByUsername(username);
            if (user.isPresent()) {
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("user", user.get());
                return ResponseEntity.ok(ApiResponse.success(responseData));
            } else {
                return ResponseEntity.status(404)
                        .body(ApiResponse.error(404, "用户不存在，用户名: " + username));
            }
        }

        // 如果提供了邮箱参数，按邮箱查询
        if (email != null && !email.trim().isEmpty()) {
            Optional<User> user = userService.getUserByEmail(email);
            if (user.isPresent()) {
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("user", user.get());
                return ResponseEntity.ok(ApiResponse.success(responseData));
            } else {
                return ResponseEntity.status(404)
                        .body(ApiResponse.error(404, "用户不存在，邮箱: " + email));
            }
        }

        // 如果提供了用户类型参数，按用户类型查询
        if (userType != null && !userType.trim().isEmpty()) {
            try {
                User.UserType userTypeEnum = User.UserType.valueOf(userType.toUpperCase());
                List<User> users = userService.getUsersByUserType(userTypeEnum);
                if (users.isEmpty()) {
                    return ResponseEntity.status(404)
                            .body(ApiResponse.error(404, "没有找到用户类型为《" + userType + "》的用户"));
                } else {
                    Map<String, Object> responseData = new HashMap<>();
                    responseData.put("users", users);
                    return ResponseEntity.ok(ApiResponse.success(responseData));
                }
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(400)
                        .body(ApiResponse.error(400, "无效的用户类型: " + userType + "。有效值: READER, LIBRARIAN, ADMIN"));
            }
        }

        // 如果提供了姓名参数，按姓名搜索
        if (name != null && !name.trim().isEmpty()) {
            List<User> users = userService.searchUsersByName(name);
            if (users.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(ApiResponse.error(404, "没有找到姓名包含《" + name + "》的用户"));
            } else {
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("users", users);
                return ResponseEntity.ok(ApiResponse.success(responseData));
            }
        }

        // 如果没有提供查询参数，返回所有用户
        List<User> users = userService.getAllUsers();
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("users", users);
        return ResponseEntity.ok(ApiResponse.success(responseData));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable String id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(ApiResponse.success(user)))
                .orElse(ResponseEntity.status(404)
                        .body(ApiResponse.error(404, "用户不存在")));
    }

    // 专门为其他服务提供的按用户名查询接口
    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse<User>> getUserByUsername(@PathVariable String username) {
        return userService.getUserByUsername(username)
                .map(user -> ResponseEntity.ok(ApiResponse.success(user)))
                .orElse(ResponseEntity.status(404)
                        .body(ApiResponse.error(404, "用户不存在，用户名: " + username)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            return ResponseEntity.status(201)
                    .body(ApiResponse.created("用户创建成功", createdUser));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400)
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody User user) {
        try {
            User updatedUser = userService.updateUser(id, user);
            return ResponseEntity.ok(ApiResponse.success("用户信息更新成功", updatedUser));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("不存在")) {
                return ResponseEntity.status(404)
                        .body(ApiResponse.error(404, e.getMessage()));
            }
            return ResponseEntity.status(400)
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    @GetMapping("/port")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPort() {
        Map<String, Object> containerData = new HashMap<>();
        containerData.put("containerName", containerName != null ? containerName : "未设置");
        containerData.put("port", externalPort != null ? externalPort : "未设置");
        return ResponseEntity.ok(ApiResponse.success(containerData));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> partialUpdateUser(
            @PathVariable String id,
            @RequestBody Map<String, Object> updates) {
        try {
            User updatedUser = userService.partialUpdateUser(id, updates);
            return ResponseEntity.ok(ApiResponse.success("用户信息部分更新成功", updatedUser));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("不存在")) {
                return ResponseEntity.status(404)
                        .body(ApiResponse.error(404, e.getMessage()));
            }
            return ResponseEntity.status(400)
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String id) {
        try {
            // 1. 首先获取用户信息
            User user = userService.getUserById(id)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + id));

            // 2. 检查用户是否有借阅记录（这里需要调用图书借阅服务）
            // 由于图书管理系统不需要很完善，我们暂时只做基本检查
            // 在实际系统中，这里应该调用借阅服务检查用户是否有未归还的图书

            // 3. 删除用户
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.noContent("用户删除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(404, e.getMessage()));
        }
    }

    // 获取可用用户（借阅未达上限的用户）
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<User>>> getAvailableUsers() {
        List<User> availableUsers = userService.getAvailableUsers();
        return ResponseEntity.ok(ApiResponse.success(availableUsers));
    }

    // 根据激活状态获取用户
    @GetMapping("/active/{active}")
    public ResponseEntity<ApiResponse<List<User>>> getUsersByActive(@PathVariable Boolean active) {
        List<User> users = userService.getUsersByActive(active);
        return ResponseEntity.ok(ApiResponse.success(users));
    }
}
