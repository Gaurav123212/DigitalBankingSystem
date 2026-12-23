package com.careercopilot.accountservice.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    private Long id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String address;
    private int age;
    private LocalDate dateOfBirth;
}