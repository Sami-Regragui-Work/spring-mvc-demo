package org.spring.demo.controller;

import jakarta.validation.Valid;
import org.spring.demo.dto.UserCreateRequest;
import org.spring.demo.model.User;
import org.spring.demo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController   // [8] STARTUP: created last (needs the service). RestController = @Controller + @ResponseBody
@RequestMapping("/api/users")   // [9] STARTUP: read once to build the route table "URL + HTTP verb -> method"
public class UserController {
    private final UserService userService;   // injected by Spring through the constructor below

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping   // [11] HandlerMapping picks this method for GET /api/users
    public List<User> getAll(@RequestParam(defaultValue = "10") int size) {   // [12] ?size=5 -> 5; missing -> "10" -> 10
        return userService.getAll(size);   // [14] the List<User> is turned into JSON by Jackson
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getOne(@PathVariable Long id) {   // [12] /api/users/3 -> id = 3
        return ResponseEntity.of(userService.getById(id));   // Optional present -> 200 + body, empty -> 404
    }

    @PostMapping
    public ResponseEntity<User> create(
            // [12] Jackson converts the JSON body into UserCreateRequest, THEN @Valid runs Bean Validation.
            // If a constraint fails, Spring throws MethodArgumentNotValidException -> HTTP 400,
            // and this method never runs.
            @Valid @RequestBody UserCreateRequest dto) {
        User created = userService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);   // [14] 201 + JSON of the created user
    }
}
