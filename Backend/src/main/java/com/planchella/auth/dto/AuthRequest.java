package com.planchella.auth.dto;

public record AuthRequest(String username, String password, String email) {
}
