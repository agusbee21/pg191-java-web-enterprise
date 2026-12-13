package com.test.krs.master.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.test.krs.master.entity.Matakuliah;

@Repository
public interface MatakuliahRepository extends JpaRepository<Matakuliah, String> {
}
