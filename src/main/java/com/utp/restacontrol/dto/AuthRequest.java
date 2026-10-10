package com.utp.restacontrol.dto;

public record AuthRequest(
        String username,
        String password
) {
}