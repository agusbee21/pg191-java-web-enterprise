package com.test.orm.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.test.orm.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
