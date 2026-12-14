package com.familymart.controller;

import com.familymart.entity.Produk;
import com.familymart.model.ResponseWrapper;
import com.familymart.model.Status;
import com.familymart.service.ProdukService;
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
@RequestMapping("/produk")
public class ProdukController {

    @Autowired
    private ProdukService produkService;

    @PostMapping("/add")
    public ResponseEntity<ResponseWrapper<Produk>> add(@RequestBody Produk produk) {
        Produk saved = produkService.add(produk);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), saved));
    }

    @GetMapping("/getAll")
    public ResponseEntity<ResponseWrapper<List<Produk>>> getAll() {
        List<Produk> data = produkService.getAll();
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), data));
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<ResponseWrapper<Produk>> getById(@PathVariable Long id) {
        Produk data = produkService.getById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), data));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ResponseWrapper<Produk>> update(@PathVariable Long id, @RequestBody Produk produk) {
        Produk updated = produkService.update(id, produk);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), updated));
    }

    @DeleteMapping("/deleteById/{id}")
    public ResponseEntity<ResponseWrapper<Object>> deleteById(@PathVariable Long id) {
        produkService.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ResponseWrapper<>(new Status("200", "Success"), null));
    }
}
