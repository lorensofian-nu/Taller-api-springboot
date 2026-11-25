package com.taskflow.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/quehubobot")
public class BotController {

    @GetMapping
    public Map<String, Object> say(){
        return Map.of(
            "saludo", "Que hubo BOOOOOOOT"
        );
    }
}
