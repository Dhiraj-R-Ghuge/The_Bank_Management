package com.bank.the.bank.repository;

import com.bank.the.bank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
Boolean existsByEmail(String email);
Optional<User> findByEmail(String email);

    boolean existsByAccountNumber(String accountNumber);

    User findByAccountNumber(String accountNumber);

    //UserDetails findByEmail(String email);
}
