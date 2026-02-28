package com.marketplace.repository;

import com.marketplace.entity.Users;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface UserRepo extends CrudRepository<Users, Integer> {
    @Query(value = "SELECT user_id FROM users WHERE BINARY email = ?1", nativeQuery = true)
    public Optional<Integer> findByEmail(String email);
}
