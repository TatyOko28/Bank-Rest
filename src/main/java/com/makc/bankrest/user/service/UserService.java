package com.makc.bankrest.user.service;

import com.makc.bankrest.user.dto.CreateUserRequest;
import com.makc.bankrest.user.dto.UpdateUserRoleRequest;
import com.makc.bankrest.user.dto.UserResponse;

import java.util.List;

/**
 * Service interface for user management operations.
 */
public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUserRole(Long id, UpdateUserRoleRequest request);

    void deleteUser(Long id);
}