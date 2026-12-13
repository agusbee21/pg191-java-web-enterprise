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
import com.test.krs.master.entity.Dosen;
import com.test.krs.master.model.DosenResponse;
import com.test.krs.master.service.DosenService;

@RestController
@RequestMapping("/dosen")
public class DosenController {

    private final DosenService dosenService;

    public DosenController(DosenService dosenService) {
        this.dosenService = dosenService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<DosenResponse> getAllDosen() {
        DosenResponse response = new DosenResponse();
        response.setDosen(dosenService.getAllDosen());
        response.setStatus(new Status(HttpStatus.OK.value(), "Success"));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getByNip")
    public ResponseEntity<DosenResponse> getByNipParam(@RequestParam("nip") String nip) {
        return buildGetByNip(nip);
    }

    @GetMapping("/getByNip/{nip}")
    public ResponseEntity<DosenResponse> getByNipPath(@PathVariable("nip") String nip) {
        return buildGetByNip(nip);
    }

    private ResponseEntity<DosenResponse> buildGetByNip(String nip) {
        DosenResponse response = new DosenResponse();
        try {
            response.setDosen(List.of(dosenService.getDosenByNip(nip)));
            response.setStatus(new Status(HttpStatus.OK.value(), "Success"));
            return ResponseEntity.ok(response);
        } catch (ServiceException se) {
            response.setStatus(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<Status> addDosen(@RequestBody Dosen dosen) {
        try {
            dosenService.saveDosen(dosen);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }

    @PutMapping("/update/{nip}")
    public ResponseEntity<Status> updateDosen(@PathVariable("nip") String nip, @RequestBody Dosen dosen) {
        try {
            dosenService.updateDosen(nip, dosen);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }

    @DeleteMapping("/delete/{nip}")
    public ResponseEntity<Status> deleteDosen(@PathVariable("nip") String nip) {
        try {
            dosenService.deleteDosen(nip);
            return ResponseEntity.ok(new Status(HttpStatus.OK.value(), "Success"));
        } catch (ServiceException se) {
            return ResponseEntity.badRequest().body(new Status(HttpStatus.BAD_REQUEST.value(), se.getMessage()));
        }
    }
}
