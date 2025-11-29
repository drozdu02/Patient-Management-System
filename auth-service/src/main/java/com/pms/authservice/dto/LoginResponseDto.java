package com.pms.authservice.dto;

import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class LoginResponseDto {
    private String token;

    public LoginResponseDto(String token) {
        this.token = token;
    }
}
