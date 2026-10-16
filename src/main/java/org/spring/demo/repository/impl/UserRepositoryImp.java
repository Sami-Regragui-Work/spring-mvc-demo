package org.spring.demo.repository.impl;

import org.spring.demo.model.User;
import org.spring.demo.repository.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository   // [6] STARTUP: first bean created (it has no dependencies); ONE singleton shared by all requests
public class UserRepositoryImp implements UserRepository {
    // THREADS: Tomcat serves each request in its own worker thread, but this singleton is shared by all of
    // them, so its state must be thread-safe: ConcurrentSkipListMap (concurrent + sorted by id) and AtomicLong
    private final Map<Long, User> store = new ConcurrentSkipListMap<>();   // ordered by id
    private final AtomicLong sequence = new AtomicLong();   // atomic counter: two requests never get the same id

    public UserRepositoryImp() {
        // [6] STARTUP: runs once when the bean is created -> seeds the in-memory "database"
        this.save(new User(null, "Sami Regragui", "sami@example.com"));
        this.save(new User(null, "Hmida L veille", "hmida@example.com"));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(store.values());   // defensive copy: callers cannot modify the store itself
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(sequence.incrementAndGet());   // [13] simulates the auto-increment id a real database would give
        }
        store.put(user.getId(), user);
        return user;
    }
}
