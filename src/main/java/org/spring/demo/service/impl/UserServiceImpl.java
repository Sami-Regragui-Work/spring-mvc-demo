package org.spring.demo.service.impl;

import org.spring.demo.dto.UserCreateRequest;
import org.spring.demo.model.User;
import org.spring.demo.repository.UserRepository;
import org.spring.demo.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service   // [7] STARTUP: created after the repository because it needs it (Spring orders beans by dependencies)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    // Single constructor -> Spring injects the UserRepository bean automatically (no @Autowired needed)
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> getAll(int size) {
        return userRepository.findAll().stream().limit(size).toList();
    }

    @Override
    public Optional<User> getById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User create(UserCreateRequest dto) {
        // [13] The service is the ONLY place where the DTO (input) becomes a User (model)
        // DTO -> model. In production, business logic lives here
        User user = new User(null, dto.getName(), dto.getEmail());
        return userRepository.save(user);
    }
}
