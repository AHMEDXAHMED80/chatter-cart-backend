package dev.ahmed.nanoerp.service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import dev.ahmed.nanoerp.JwtUtil;
import dev.ahmed.nanoerp.dto.AuthResponse;
import dev.ahmed.nanoerp.dto.LoginRequest;
import dev.ahmed.nanoerp.dto.RegisterRequest;
import dev.ahmed.nanoerp.mapper.UserMapper;
import dev.ahmed.nanoerp.model.User;
import dev.ahmed.nanoerp.repository.UserRepository;
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public AuthResponse RefreshTokens(String oldRefreshToken){
        if (oldRefreshToken == null || oldRefreshToken.isEmpty()) {
            throw dev.ahmed.nanoerp.exception.DomainException.validation("Refresh token is missing");
        }
        
        try {
            if (JwtUtil.validateTokenRefresh(oldRefreshToken)) {
                // Extract user info from token (don't trust client data)
                Long userId = Long.parseLong(JwtUtil.extractId(oldRefreshToken));
                String userRole = JwtUtil.extractRole(oldRefreshToken);
                
                // TODO: Add database validation to ensure user is still active
                User dbUser = userRepository.findById(userId).orElse(null);
                if (dbUser == null || !dbUser.isActive()) {
                    throw dev.ahmed.nanoerp.exception.DomainException.unauthorized("User is not active");
                }
                
                // Generate new tokens (token rotation for security)
                String newRefreshToken = JwtUtil.generateRefreshTokon(userId, userRole);
                String newAccessToken = JwtUtil.generateAccessesToken(userId, userRole);
                
                return new AuthResponse(UserMapper.toResponse(dbUser), newAccessToken, newRefreshToken);
            }
        } catch (Exception e) {
            // Log error and throw unauthorized for any parsing/validation errors
            // logger.error("Token refresh failed", e);
            throw dev.ahmed.nanoerp.exception.DomainException.unauthorized("Token refresh failed");
        }

        // Throw unauthorized if refresh token is invalid
        throw dev.ahmed.nanoerp.exception.DomainException.unauthorized("Invalid refresh token");
    }
    


    public AuthResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email)){
            throw dev.ahmed.nanoerp.exception.DomainException.conflict("Email already in use");
        }
        
        User user = new User();

        user.setFullName(request.fullName.trim());
        user.setEmail(request.email);
        user.setbirthdate(request.birthdate);
        user.setPassword(passwordEncoder.encode(request.password));
        user.setRole(request.role);
        user.setActive(true);
        user.setGender(request.gender);
        userRepository.save(user);
        Long userId = user.getId();
        String role= user.getRole().name();
        String accessToken= JwtUtil.generateAccessesToken(userId, role);
        String refreshToken = JwtUtil.generateRefreshTokon(userId, role);
        AuthResponse auth = new AuthResponse(UserMapper.toResponse(user), accessToken, refreshToken);
        return auth;
    }

    public AuthResponse login(LoginRequest request){
        if (request == null || request.email == null || request.email.trim().isEmpty() ||
            request.password == null || request.password.isEmpty()) {
            throw dev.ahmed.nanoerp.exception.DomainException.validation("Please fill all the missing fields");
        }

        User user = userRepository.findByEmail(request.email);
        if (user == null) {
            throw dev.ahmed.nanoerp.exception.DomainException.notFound("The email is not registered");
        }

        if (!passwordEncoder.matches(request.password, user.getPassword())) {
            throw dev.ahmed.nanoerp.exception.DomainException.business("The email or password is incorrect");
        }

        // Activate user on successful login
        if (!user.isActive()) {
            user.setActive(true);
            userRepository.save(user);
        }

        // Return a safe DTO (no password hash)

        String userRole=user.getRole().name();
        Long userId = user.getId();

        String accessToken=JwtUtil.generateAccessesToken(userId, userRole);
        String refreshToken=JwtUtil.generateRefreshTokon(userId, userRole);

        
        AuthResponse auth = new AuthResponse(UserMapper.toResponse(user), accessToken, refreshToken);

        return auth;
    }


}
