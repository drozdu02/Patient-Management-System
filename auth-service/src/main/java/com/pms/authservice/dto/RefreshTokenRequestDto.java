package com.pms.authservice.dto;

import lombok.Data;
import lombok.Getter;

import java.util.Map;

@Data
@Getter
public class RefreshTokenRequestDto {
    private Map<String, String> payload;

    public RefreshTokenRequestDto(Map<String, String> payload) {
        this.payload = payload;
    }
}
