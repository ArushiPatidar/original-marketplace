package com.marketplace.repository;

import com.marketplace.entity.Authentication;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface AuthenticationRepo extends CrudRepository<Authentication, Integer> {
    @Query(value = "SELECT * FROM authentication WHERE BINARY email = ?1", nativeQuery = true)
    public Optional<Authentication> findByEmail(String email);
}
