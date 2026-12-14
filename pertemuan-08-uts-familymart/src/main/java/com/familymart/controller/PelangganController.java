package com.familymart.controller;

import com.familymart.entity.Pelanggan;
import com.familymart.model.ResponseWrapper;
import com.familymart.model.Status;
import com.familymart.service.PelangganService;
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
@RequestMapping("/pelanggan")
public class PelangganController {

    @Autowired
    private PelangganService pelangganService;

    @PostMapping("/add")
    public ResponseEntity<ResponseWrapper<Pelanggan>> add(@RequestBody Pelanggan pelanggan) {
        Pelanggan saved = pelangganService.add(pelanggan);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), saved));
    }

    @GetMapping("/getAll")
    public ResponseEntity<ResponseWrapper<List<Pelanggan>>> getAll() {
        List<Pelanggan> data = pelangganService.getAll();
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), data));
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ResponseWrapper<Pelanggan>> getById(@PathVariable Long id) {
        Pelanggan data = pelangganService.getById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), data));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ResponseWrapper<Pelanggan>> update(@PathVariable Long id, @RequestBody Pelanggan pelanggan) {
        Pelanggan updated = pelangganService.update(id, pelanggan);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), updated));
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ResponseWrapper<Object>> deleteById(@PathVariable Long id) {
        pelangganService.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), null));
    }
}
