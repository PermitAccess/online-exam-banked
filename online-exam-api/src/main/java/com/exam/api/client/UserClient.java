package com.exam.api.client;

import com.exam.api.dto.UserDTO;
import com.exam.common.core.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 用户服务 Feign 客户端
 * name = "user-service"：必须与 user-service 在 Nacos 中注册的服务名完全一致
 * path = "/user"：统一提取接口的前缀路径
 */
@FeignClient(name = "user-service", path = "/user")
public interface UserClient {

    /**
     * 根据用户 ID 获取用户信息
     * 注意：这里的路径加上类上的 path，实际上请求的是 user-service 的 /user/info 接口
     */
    @GetMapping("/info")
    Result<UserDTO> getUserById(@RequestParam("userId") Long userId);

}