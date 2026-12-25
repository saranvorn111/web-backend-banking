package saran.spring.banking.dto;

import saran.spring.banking.entity.Role;
import saran.spring.banking.entity.User;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role
) {

    public static UserResponse fromUserEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
