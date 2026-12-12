package com.resolveai.user.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private String role;

    private boolean active;

    private Instant createdAt;
}