package com.example.Ecom_AI.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Controller class to create Rest API to return welcome on "/hello"
@RestController
public class HelloController {

    @GetMapping("/hello")
    public String greet(){
        return"Welcome to telusko";
    }
}
