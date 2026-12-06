package com.example.demo.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class EnrollController {
    @PostMapping("/enroll")
    public ResponseEntity<Void> enrollStudent() {
        return ResponseEntity.ok().build();
    }
}
