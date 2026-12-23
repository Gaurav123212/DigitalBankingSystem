package com.careercopilot.accountservice.client;

import com.careercopilot.accountservice.dto.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "User-Service")
public interface UserClient {

    @GetMapping("/api/v1/user-service/getUser/{id}")
    UserResponseDto getUserById(@PathVariable("id") Long id);
}