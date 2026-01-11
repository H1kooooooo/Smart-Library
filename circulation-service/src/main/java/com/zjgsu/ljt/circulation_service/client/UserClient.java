package com.zjgsu.ljt.circulation_service.client;

import com.zjgsu.ljt.circulation_service.common.ApiResponse;
import com.zjgsu.ljt.circulation_service.model.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// 配置fallback以实现熔断降级
@FeignClient(
    name = "user-service",
    fallback = UserClientFallback.class
)
public interface UserClient {

    @GetMapping("/api/users/username/{username}")
    ApiResponse<UserDto> getUserByUsername(@PathVariable("username") String username);

    @GetMapping("/api/users/{id}")
    ApiResponse<UserDto> getUserById(@PathVariable("id") String id);

    @PatchMapping("/api/users/{id}")
    ApiResponse<UserDto> partialUpdateUser(
            @PathVariable("id") String id,
            @RequestBody Map<String, Object> updates);
}
