package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.test;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController3 {
    
    @GetMapping("/test3")
    public String test() {
        System.out.println("TestApiController3");
        return "It just workes";
    }
}