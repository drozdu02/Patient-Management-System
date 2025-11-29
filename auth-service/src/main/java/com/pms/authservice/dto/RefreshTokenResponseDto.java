package com.pms.authservice.dto;

import lombok.Data;
import lombok.Getter;

import java.util.Map;

@Data
@Getter
public class RefreshTokenResponseDto {
    private Map<String, String> responseToken;

    public RefreshTokenResponseDto(Map<String, String> responseToken) {
        this.responseToken = responseToken;
    }
}
