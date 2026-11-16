package com.test.orm.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.orm.entity.User;
import com.test.orm.jdbc.JdbcUserDao;
import com.test.orm.jdbcTemplate.JdbcTemplateUserDao;
import com.test.orm.jpa.UserRepository;
import com.test.orm.mybatis.UserMapper;

@RestController
@RequestMapping("/users")
public class UserController {

    private final JdbcUserDao jdbcDao;
    private final JdbcTemplateUserDao jdbcTemplateDao;
    private final UserMapper userMapper;
    private final UserRepository userRepository;

    public UserController(JdbcUserDao jdbcDao, JdbcTemplateUserDao jdbcTemplateDao,
                          UserMapper userMapper, UserRepository userRepository) {
        this.jdbcDao = jdbcDao;
        this.jdbcTemplateDao = jdbcTemplateDao;
        this.userMapper = userMapper;
        this.userRepository = userRepository;
    }

    @GetMapping("/jdbc/{id}")
    public User getJdbc(@PathVariable Long id) {
        return jdbcDao.getUserById(id);
    }

    @GetMapping("/jdbc-template/{id}")
    public User getJdbcTemplate(@PathVariable Long id) {
        return jdbcTemplateDao.getUserById(id);
    }

    @GetMapping("/mybatis/{id}")
    public User getMyBatis(@PathVariable Long id) {
        return userMapper.getUserById(id);
    }

    // ===== Tugas 2: endpoint cari user berdasarkan email =====
    @GetMapping("/mybatis/email/{email}")
    public User getMyBatisByEmail(@PathVariable String email) {
        return userMapper.findByEmail(email);
    }

    // ===== Tugas 4: data User ikut membawa Profile (relasi @OneToOne) =====
    @GetMapping("/jpa/{id}")
    public User getJPA(@PathVariable Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // ===== Tugas 1: simpan User baru lewat JDBC manual =====
    @PostMapping("/jdbc")
    public User saveJdbc(@RequestBody User user) {
        return jdbcDao.save(user);
    }

    // ===== Tugas 1: simpan User baru lewat JPA (save bawaan JpaRepository) =====
    @PostMapping("/jpa")
    public User saveJpa(@RequestBody User user) {
        return userRepository.save(user);
    }
}
