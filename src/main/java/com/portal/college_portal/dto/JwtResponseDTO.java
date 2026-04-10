package com.portal.college_portal.dto;

public class JwtResponseDTO {
    private String token;
    private String type;
    private Long userId;
    private String email;
    private String name;
    private String role;

    public JwtResponseDTO(String token, Long userId, String email, String name, String role) {
        this.token = token;
        this.type = "Bearer";
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = role;
    }

    public String getToken() { return token; }
    public String getType() { return type; }
    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getRole() { return role; }
}
