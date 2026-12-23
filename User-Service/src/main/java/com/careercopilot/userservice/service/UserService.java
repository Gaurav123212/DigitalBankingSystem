package com.careercopilot.userservice.service;

import com.careercopilot.userservice.dto.userRequestDto;
import com.careercopilot.userservice.dto.userResponseDto;

public interface UserService {
    userResponseDto createUser(userRequestDto requestDto);
    userResponseDto getUserById(Long id);
    userResponseDto updateUser(Long id, userRequestDto requestDto);
    void deleteUser(Long id);
}