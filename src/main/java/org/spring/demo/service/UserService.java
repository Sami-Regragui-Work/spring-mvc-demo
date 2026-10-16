package org.spring.demo.service;

import org.spring.demo.dto.UserCreateRequest;
import org.spring.demo.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> getAll(int size);
    Optional<User> getById(Long id);
    User create(UserCreateRequest dto);
}
