package com.careercopilot.userservice.service;

import com.careercopilot.userservice.dto.userRequestDto;
import com.careercopilot.userservice.dto.userResponseDto;
import com.careercopilot.userservice.entity.user;
import com.careercopilot.userservice.mapper.UserMapper;
import com.careercopilot.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public userResponseDto createUser(userRequestDto requestDto) {

        if(userRepository.existsByPhone(requestDto.getPhone())) {
            throw new RuntimeException("User already exists with phone: " + requestDto.getPhone());
        }

        user user = userMapper.requestDtoToUserEntity(requestDto);
        user savedUser = userRepository.save(user);

        return userMapper.userEntityToUserResponseDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public userResponseDto getUserById(Long id) {

        user user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        return userMapper.userEntityToUserResponseDto(user);
    }

    @Override
    @Transactional
    public userResponseDto updateUser(Long id, userRequestDto requestDto) {

        user existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        existingUser.setName(requestDto.getName());
        existingUser.setEmail(requestDto.getEmail());
        existingUser.setPassword(requestDto.getPassword());
        existingUser.setPhone(requestDto.getPhone());
        existingUser.setAddress(requestDto.getAddress());
        existingUser.setAge(requestDto.getAge());
        existingUser.setDateOfBirth(requestDto.getDateOfBirth());

        user updatedUser = userRepository.save(existingUser);

        return userMapper.userEntityToUserResponseDto(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {

        user existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        userRepository.delete(existingUser);
    }
}