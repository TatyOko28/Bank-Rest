package com.makc.bankrest.user.service.impl;

import com.makc.bankrest.common.exception.ResourceNotFoundException;
import com.makc.bankrest.user.dto.CreateUserRequest;
import com.makc.bankrest.user.dto.UpdateUserRoleRequest;
import com.makc.bankrest.user.dto.UserResponse;
import com.makc.bankrest.user.entity.User;
import com.makc.bankrest.user.mapper.UserMapper;
import com.makc.bankrest.user.repository.UserRepository;
import com.makc.bankrest.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Default implementation of user management service.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a new user.
     *
     * @param request user creation request
     * @return created user response
     */
    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        return userMapper.toResponse(userRepository.save(user));
    }

    /**
     * Returns all users.
     *
     * @return list of users
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userMapper.toResponseList(userRepository.findAll());
    }

    /**
     * Finds user by id.
     *
     * @param id user id
     * @return user response
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserByIdOrThrow(id));
    }

    /**
     * Updates user role.
     *
     * @param id user id
     * @param request role update request
     * @return updated user response
     */
    @Override
    @Transactional
    public UserResponse updateUserRole(Long id, UpdateUserRoleRequest request) {
        User user = findUserByIdOrThrow(id);
        user.setRole(request.getRole());
        return userMapper.toResponse(userRepository.save(user));
    }

    /**
     * Deletes user by id.
     *
     * @param id user id
     */
    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUserByIdOrThrow(id);
        userRepository.delete(user);
    }

    private User findUserByIdOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}