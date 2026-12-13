package com.test.krs.transaction.controller;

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
import com.test.krs.transaction.entity.Krs;
import com.test.krs.transaction.model.KrsResponse;
import com.test.krs.transaction.service.KrsService;

@RestController
@RequestMapping("/krs")
public class KrsController {

    private final KrsService krsService;

    public KrsController(KrsService krsService) {
        this.krsService = krsService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<KrsResponse> getAllKrs() {
        Status status = new Status();
        KrsResponse response = new KrsResponse();
        HttpStatus httpStatus;
        try {
            response.setKrs(krsService.getAllKrs());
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
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @GetMapping("/getById")
    public ResponseEntity<KrsResponse> getKrsByIdParam(@RequestParam("id") Long id) {
        return buildGetByIdResponse(id);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<KrsResponse> getKrsByIdPath(@PathVariable("id") Long id) {
        return buildGetByIdResponse(id);
    }

    private ResponseEntity<KrsResponse> buildGetByIdResponse(Long id) {
        Status status = new Status();
        KrsResponse response = new KrsResponse();
        HttpStatus httpStatus;
        try {
            Krs krs = krsService.getKrsById(id);
            response.setKrs(List.of(krs));
            httpStatus = HttpStatus.OK;
            status.setResponseCode(HttpStatus.OK.value());
            status.setResponseMessage("Success");
        } catch (ServiceException se) {
            httpStatus = HttpStatus.BAD_REQUEST;
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            response.setKrs(null);
        } catch (Exception e) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            response.setKrs(null);
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @PostMapping("/add")
    public ResponseEntity<Status> addKrs(@RequestBody Krs krs) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            krsService.saveKrs(krs);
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
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Status> updateKrs(@PathVariable("id") Long id, @RequestBody Krs krs) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            krsService.updateKrs(id, krs);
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
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @DeleteMapping({"/delete/{id}", "/deleteById/{id}"})
    public ResponseEntity<Status> deleteKrsById(@PathVariable("id") Long id) {
        Status status = new Status();
        HttpStatus httpStatus;
        try {
            krsService.deleteKrsById(id);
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
        }
        return new ResponseEntity<>(status, httpStatus);
    }
}
