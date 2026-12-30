package com.stockTrack.backend.service;

// user management and BCrypt

import com.stockTrack.backend.entity.Role;
import com.stockTrack.backend.entity.User;
import com.stockTrack.backend.exception.BadRequestException;
import com.stockTrack.backend.exception.ConflictException;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public User addUser(User user) {
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BadRequestException("Password is required");
        }
        if (repository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new ConflictException("A user with this email already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole(Role.STAFF);
        }
        if (user.getActive() == null) {
            user.setActive(true);
        }
        return repository.save(user);
    }

    public Page<User> getUsers(String search, Role role, Boolean active, Pageable pageable) {
        return repository.search(search, role, active, pageable);
    }

    public User getUserById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public User updateUser(Long id, User user) {
        User existing = getUserById(id);

        if (!existing.getEmail().equalsIgnoreCase(user.getEmail())
                && repository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new ConflictException("A user with this email already exists");
        }

        existing.setFullName(user.getFullName());
        existing.setEmail(user.getEmail());
        if (user.getRole() != null) {
            existing.setRole(user.getRole());
        }
        if (user.getActive() != null) {
            existing.setActive(user.getActive());
        }
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return repository.save(existing);
    }

    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("User not found: " + id);
        }
        repository.deleteById(id);
    }
}
