package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.test;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController2 {
    
    @GetMapping("/test2")
    public String test() {
        System.out.println("TestApiController2");
        return "The second test that definitely works";
    }
}
