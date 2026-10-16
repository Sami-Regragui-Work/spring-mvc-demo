package org.spring.demo.controller;

import jakarta.validation.Valid;
import org.spring.demo.dto.UserCreateRequest;
import org.spring.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller   // NOT @RestController: return values are VIEW NAMES resolved by the ViewResolver, not JSON
@RequestMapping("/users")   // [9] STARTUP: route table entry, like in UserController
public class UserViewController {

    private final UserService userService;   // injected through the constructor below (same mechanism)

    public UserViewController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/new")   // [11] GET /users/new
    public String form(Model model) {   // Model = the "M" of MVC: data handed from the controller to the view
        // The key "user" must match modelAttribute="user" in the JSP.
        // An empty object lets the form tags bind the inputs to its fields
        model.addAttribute("user", new UserCreateRequest());
        return "user-form";   // [14] logical view name -> ViewResolver -> /WEB-INF/views/user-form.jsp
    }

    @PostMapping   // [11] POST /users (form submit)
    public String create(
            // [12] @ModelAttribute: binds the form fields to the DTO through its SETTERS (this is why they exist).
            // The name "user" is the same key as in the JSP.
            @Valid @ModelAttribute("user")
            // BindingResult MUST come right after the validated parameter. Otherwise, Spring throws an
            // exception instead of letting us handle the errors here.
            UserCreateRequest dto, BindingResult errors) {
        if (errors.hasErrors()) return "user-form";   // re-render the same page: <form:errors> reads the messages from errors
        userService.create(dto);
        // Post/Redirect/Get: HTTP 302 -> the browser makes a NEW GET /api/users.
        // Avoids a duplicate submission if the user refreshes the page
        return "redirect:/api/users";
    }
}