package com.test.mahasiswa.controller;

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

import com.test.mahasiswa.entity.Mahasiswa;
import com.test.mahasiswa.exception.ServiceException;
import com.test.mahasiswa.model.MahasiswaResponse;
import com.test.mahasiswa.model.Status;
import com.test.mahasiswa.service.MahasiswaService;

@RestController
@RequestMapping("/mahasiswa")
public class MahasiswaController {

    private final MahasiswaService mahasiswaService;

    public MahasiswaController(MahasiswaService mahasiswaService) {
        this.mahasiswaService = mahasiswaService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<MahasiswaResponse> getAllMahasiswa() {
        Status status = new Status();
        MahasiswaResponse response = new MahasiswaResponse();
        HttpStatus httpStatus;
        try {
            response.setMahasiswaList(mahasiswaService.getAllMahasiswa());
            httpStatus = HttpStatus.OK;
            status.setResponseCode(HttpStatus.OK.value());
            status.setResponseMessage("Success");
        } catch (ServiceException se) {
            httpStatus = HttpStatus.BAD_REQUEST;
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            e.printStackTrace();
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @GetMapping("/getByNim/{nim}")
    public ResponseEntity<MahasiswaResponse> getByNimPath(@PathVariable String nim) {
        return buildGetByNimResponse(nim);
    }

    @GetMapping("/getByNim")
    public ResponseEntity<MahasiswaResponse> getByNimParam(@RequestParam String nim) {
        return buildGetByNimResponse(nim);
    }

    private ResponseEntity<MahasiswaResponse> buildGetByNimResponse(String nim) {
        Status status = new Status();
        MahasiswaResponse response = new MahasiswaResponse();
        HttpStatus httpStatus;
        try {
            Mahasiswa mahasiswa = mahasiswaService.getMahasiswaByNim(nim);
            response.setMahasiswaList(List.of(mahasiswa));
            httpStatus = HttpStatus.OK;
            status.setResponseCode(HttpStatus.OK.value());
            status.setResponseMessage("Success");
        } catch (ServiceException se) {
            httpStatus = HttpStatus.BAD_REQUEST;
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            e.printStackTrace();
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @PostMapping("/add")
    public ResponseEntity<Status> addMahasiswa(@RequestBody Mahasiswa mahasiswa) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            mahasiswaService.saveMahasiswa(mahasiswa);
            httpStatus = HttpStatus.OK;
            status.setResponseCode(HttpStatus.OK.value());
            status.setResponseMessage("Success");
        } catch (ServiceException se) {
            httpStatus = HttpStatus.BAD_REQUEST;
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            e.printStackTrace();
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping("/update/{nim}")
    public ResponseEntity<Status> updateMahasiswa(@PathVariable String nim, @RequestBody Mahasiswa mahasiswa) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            mahasiswaService.updateMahasiswa(nim, mahasiswa);
            httpStatus = HttpStatus.OK;
            status.setResponseCode(HttpStatus.OK.value());
            status.setResponseMessage("Success");
        } catch (ServiceException se) {
            httpStatus = HttpStatus.BAD_REQUEST;
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            e.printStackTrace();
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @DeleteMapping({"/delete/{nim}", "/deleteByNim/{nim}"})
    public ResponseEntity<Status> deleteMahasiswaByNim(@PathVariable String nim) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            mahasiswaService.deleteMahasiswaByNim(nim);
            httpStatus = HttpStatus.OK;
            status.setResponseCode(HttpStatus.OK.value());
            status.setResponseMessage("Success");
        } catch (ServiceException se) {
            httpStatus = HttpStatus.BAD_REQUEST;
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            e.printStackTrace();
        }
        return new ResponseEntity<>(status, httpStatus);
    }
}
