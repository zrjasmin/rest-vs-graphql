package com.ba.core.service;

import com.ba.core.exception.BadRequestException;
import com.ba.core.exception.ForbiddenException;
import com.ba.core.exception.NotFoundException;
import com.ba.core.model.Role;
import com.ba.core.model.User;
import com.ba.core.repository.jpa.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserById(long userId) {

        return userRepository.findById(userId)
                .orElseThrow(()-> new NotFoundException("User nicht gefunden: " + userId));
    }

    public User getUserByEmail(String email) {
        if(email == null || email.isBlank()) throw new BadRequestException("Email darf nicht null sein");

        return userRepository.findByEmail(email).orElseThrow(()-> new NotFoundException("User nicht gefunden: " + email));
    }

    public void assertRole(long userId, Role expectedRole) {
        if(expectedRole == null) throw new BadRequestException("expectedRol darf nicht null sein");

        User user = getUserById(userId);
        if(user.getRole() != expectedRole) {
            throw new ForbiddenException("User " + userId + "hat nicht die Rolle " + expectedRole);
        }
    }

    public boolean existsByEmail(String email) {
        if (email == null || email.isBlank()) return false;
        return userRepository.existsByEmail(email.trim());
    }






}
