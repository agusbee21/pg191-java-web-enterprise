package com.test.krs.transaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.test.krs.transaction.entity.Krs;

@Repository
public interface KrsRepository extends JpaRepository<Krs, Long> {
}
