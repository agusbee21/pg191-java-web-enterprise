package com.test.orm.mybatis;

import org.apache.ibatis.annotations.Mapper;

import com.test.orm.entity.User;

@Mapper
public interface UserMapper {
    User getUserById(Long id);

    // ===== Tugas 2: cari User berdasarkan email =====
    User findByEmail(String email);
}
