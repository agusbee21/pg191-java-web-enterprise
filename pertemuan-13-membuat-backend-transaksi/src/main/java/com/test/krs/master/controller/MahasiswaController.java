package com.test.krs.master.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.test.krs.base.model.Status;
import com.test.krs.exception.ServiceException;
import com.test.krs.master.entity.Mahasiswa;
import com.test.krs.master.model.MahasiswaResponse;
import com.test.krs.master.service.MahasiswaService;

@RestController
@RequestMapping("/mahasiswa")
public class MahasiswaController {

    private final MahasiswaService mahasiswaService;

    public MahasiswaController(MahasiswaService mahasiswaService) {
        this.mahasiswaService = mahasiswaService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<MahasiswaResponse> getAllMahasiswa() {
        MahasiswaResponse response = new MahasiswaResponse();
        response.setMahasiswa(mahasiswaService.getAllMahasiswa());
        response.setStatus(new Status(HttpStatus.OK.value(), "Success"));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getByNim")
    public ResponseEntity<MahasiswaResponse> getByNimParam(@RequestParam("nim") String nim) {
        return buildGetByNim(nim);
    }

    @GetMapping("/getByNim/{nim}")
    public ResponseEntity<MahasiswaResponse> getByNimPath(@PathVariable("nim") String nim) {
        return buildGetByNim(nim);
    }

    private ResponseEntity<MahasiswaResponse> buildGetByNim(String nim) {
        MahasiswaResponse response = new MahasiswaResponse();
        try {
            response.setMahasiswa(List.of(mahasiswaService.getMahasiswaByNim(nim)));
            response.setStatus(new Status(HttpStatus.OK.value(), "Success"));
            return ResponseEntity.ok(response);
        } catch (ServiceException se) {
            response.setStatus(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<Status> addMahasiswa(@RequestBody Mahasiswa mahasiswa) {
        try {
            mahasiswaService.saveMahasiswa(mahasiswa);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }

    @PutMapping("/update/{nim}")
    public ResponseEntity<Status> updateMahasiswa(@PathVariable("nim") String nim, @RequestBody Mahasiswa mahasiswa) {
        try {
            mahasiswaService.updateMahasiswa(nim, mahasiswa);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }

    @DeleteMapping("/delete/{nim}")
    public ResponseEntity<Status> deleteMahasiswa(@PathVariable("nim") String nim) {
        try {
            mahasiswaService.deleteMahasiswa(nim);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }
}
