package dev.ahmed.nanoerp.mapper;

import org.springframework.stereotype.Component;
import dev.ahmed.nanoerp.dto.UserResponse;
import dev.ahmed.nanoerp.model.User;

@Component
public class UserMapper {
    public static UserResponse toResponse(User u){
        UserResponse r = new UserResponse();
        r.setId(u.getId());
        r.setFullName(u.getFullName());
        r.setEmail(u.getEmail());
        r.setRole(u.getRole().name());
        r.setGender(u.getGender().name());
        return r;
    }
}
