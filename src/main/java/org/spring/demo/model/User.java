package org.spring.demo.model;

public class User {   // The "M" of MVC. Returned as-is by the REST controller; Jackson reads it through the getters
    private Long id;
    private String name;
    private String email;

    public User() {}   // no-arg constructor: required by many frameworks (Jackson deserialization, JPA later)

    public User(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}