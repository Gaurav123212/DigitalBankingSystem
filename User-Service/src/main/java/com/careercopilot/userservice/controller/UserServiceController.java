package com.careercopilot.userservice.controller;

import com.careercopilot.userservice.dto.userRequestDto;
import com.careercopilot.userservice.dto.userResponseDto;
import com.careercopilot.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(("/api/v1/user-service"))
@RequiredArgsConstructor
public class UserServiceController {

    private final UserService userService;

    @GetMapping("/getUser/{id}")
    public ResponseEntity<userResponseDto> getUserByID(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping("/createUser")
    public ResponseEntity<userResponseDto> createUser(@RequestBody userRequestDto requestDto) {
        return ResponseEntity.ok(userService.createUser(requestDto));
    }

    @PutMapping("/updateUser/{id}")
    public ResponseEntity<userResponseDto> updateUser(@PathVariable Long id, @RequestBody userRequestDto requestDto) {
        return ResponseEntity.ok(userService.updateUser(id, requestDto));
    }

    @DeleteMapping("/deleteUser/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

}