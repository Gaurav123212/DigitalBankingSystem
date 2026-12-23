package com.careercopilot.userservice.mapper;

import com.careercopilot.userservice.dto.userRequestDto;
import com.careercopilot.userservice.dto.userResponseDto;
import com.careercopilot.userservice.entity.user;
import org.apache.catalina.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public user requestDtoToUserEntity(userRequestDto requestDto) {
        if(requestDto == null) {
            return null;
        }

        return user.builder()
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .password(requestDto.getPassword())
                .phone(requestDto.getPhone())
                .address(requestDto.getAddress())
                .age(requestDto.getAge())
                .dateOfBirth(requestDto.getDateOfBirth())
                .build();
    }

    public userResponseDto userEntityToUserResponseDto(user user) {
        if(user == null) {
            return null;
        }

        return userResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .password(user.getPassword())
                .phone(user.getPhone())
                .address(user.getAddress())
                .age(user.getAge())
                .dateOfBirth(user.getDateOfBirth())
                .build();
    }

}