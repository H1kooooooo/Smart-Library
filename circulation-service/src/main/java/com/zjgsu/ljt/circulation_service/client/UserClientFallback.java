package com.zjgsu.ljt.circulation_service.client;

import com.zjgsu.ljt.circulation_service.common.ApiResponse;
import com.zjgsu.ljt.circulation_service.model.UserDto;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class UserClientFallback implements UserClient {

    @Override
    public ApiResponse<UserDto> getUserByUsername(String username) {
        // 创建默认用户对象
        UserDto defaultUser = new UserDto();
        defaultUser.setUsername(username);
        // 设置其他必要字段，避免NPE
        return ApiResponse.error(506, "用户服务暂时不可用，无法获取用户信息（用户名: " + username + "）");
    }

    @Override
    public ApiResponse<UserDto> getUserById(String id) {
        UserDto defaultUser = new UserDto();
        defaultUser.setId(id);
        return ApiResponse.error(506, "用户服务暂时不可用，无法获取用户信息（ID: " + id + "）");
    }

    @Override
    public ApiResponse<UserDto> partialUpdateUser(String id, Map<String, Object> updates) {
        UserDto defaultUser = new UserDto();
        defaultUser.setId(id);
        return ApiResponse.error(506, "用户服务暂时不可用，无法更新用户信息（ID: " + id + "）");
    }
}