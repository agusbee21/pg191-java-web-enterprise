package com.familymart.controller;

import com.familymart.entity.Karyawan;
import com.familymart.model.ResponseWrapper;
import com.familymart.model.Status;
import com.familymart.service.KaryawanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/karyawan")
public class KaryawanController {

    @Autowired
    private KaryawanService karyawanService;

    @PostMapping("/add")
    public ResponseEntity<ResponseWrapper<Karyawan>> add(@RequestBody Karyawan karyawan) {
        Karyawan saved = karyawanService.add(karyawan);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), saved));
    }

    @GetMapping("/getAll")
    public ResponseEntity<ResponseWrapper<List<Karyawan>>> getAll() {
        List<Karyawan> data = karyawanService.getAll();
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), data));
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ResponseWrapper<Karyawan>> getById(@PathVariable Long id) {
        Karyawan data = karyawanService.getById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), data));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ResponseWrapper<Karyawan>> update(@PathVariable Long id, @RequestBody Karyawan karyawan) {
        Karyawan updated = karyawanService.update(id, karyawan);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), updated));
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ResponseWrapper<Object>> deleteById(@PathVariable Long id) {
        karyawanService.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), null));
    }
}
