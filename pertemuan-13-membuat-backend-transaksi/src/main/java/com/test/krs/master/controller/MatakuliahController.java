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
import com.test.krs.master.entity.Matakuliah;
import com.test.krs.master.model.MatakuliahResponse;
import com.test.krs.master.service.MatakuliahService;

@RestController
@RequestMapping("/matakuliah")
public class MatakuliahController {

    private final MatakuliahService matakuliahService;

    public MatakuliahController(MatakuliahService matakuliahService) {
        this.matakuliahService = matakuliahService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<MatakuliahResponse> getAllMatakuliah() {
        MatakuliahResponse response = new MatakuliahResponse();
        response.setMatakuliah(matakuliahService.getAllMatakuliah());
        response.setStatus(new Status(HttpStatus.OK.value(), "Success"));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getByKode")
    public ResponseEntity<MatakuliahResponse> getByKodeParam(@RequestParam("kodeMatkul") String kodeMatkul) {
        return buildGetByKode(kodeMatkul);
    }

    @GetMapping("/getByKode/{kodeMatkul}")
    public ResponseEntity<MatakuliahResponse> getByKodePath(@PathVariable("kodeMatkul") String kodeMatkul) {
        return buildGetByKode(kodeMatkul);
    }

    private ResponseEntity<MatakuliahResponse> buildGetByKode(String kodeMatkul) {
        MatakuliahResponse response = new MatakuliahResponse();
        try {
            response.setMatakuliah(List.of(matakuliahService.getMatakuliahByKode(kodeMatkul)));
            response.setStatus(new Status(HttpStatus.OK.value(), "Success"));
            return ResponseEntity.ok(response);
        } catch (ServiceException se) {
            response.setStatus(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<Status> addMatakuliah(@RequestBody Matakuliah matakuliah) {
        try {
            matakuliahService.saveMatakuliah(matakuliah);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }

    @PutMapping("/update/{kodeMatkul}")
    public ResponseEntity<Status> updateMatakuliah(
            @PathVariable("kodeMatkul") String kodeMatkul,
            @RequestBody Matakuliah matakuliah) {
        try {
            matakuliahService.updateMatakuliah(kodeMatkul, matakuliah);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }

    @DeleteMapping("/delete/{kodeMatkul}")
    public ResponseEntity<Status> deleteMatakuliah(@PathVariable("kodeMatkul") String kodeMatkul) {
        try {
            matakuliahService.deleteMatakuliah(kodeMatkul);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }
}
