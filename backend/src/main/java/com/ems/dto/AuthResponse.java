package com.ems.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String firstName;
    private String lastName;
    private String nickname;
    private String website;
    private String bio;
    private String role;
    private Boolean mustChangePassword;
}
