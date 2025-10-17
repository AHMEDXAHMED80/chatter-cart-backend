package dev.ahmed.nanoerp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.ahmed.nanoerp.model.User;
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    User findByEmail(String email);
    
}


