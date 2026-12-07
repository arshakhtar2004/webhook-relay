package com.example.restservice;

import org.springframework.stereotype.Component;

@Component
public class respondOk {
    public String respondOk() {
        return "200 Ok";
    }
}