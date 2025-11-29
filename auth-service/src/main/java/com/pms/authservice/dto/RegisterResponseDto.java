package com.pms.authservice.dto;

import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class RegisterResponseDto {
    private String message;

    public RegisterResponseDto(String message) {
        this.message = message;
    }
}
