
package com.skillexchange.dto;

import com.skillexchange.entity.Role;

public record LoginResponse(
        String token,
        String tokenType,
        Long id,
        String email,
        String fullName,
        Role role) {
}
