package com.geekup.concertbooking.repository;

import com.geekup.concertbooking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
