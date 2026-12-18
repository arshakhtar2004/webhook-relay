package com.example.restservice;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class respondOk {
    public ResponseEntity<String> respondOk() {
        return ResponseEntity.ok("Success");
    }
}