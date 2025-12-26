package com.example.userservice.controller;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/{id}")
    public Map<String, Object> getUser(@PathVariable String id) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", id);
        m.put("name", "User-" + id);
        return m;
    }

    @GetMapping("/delay/{id}")
    public Map<String, Object> getUserWithDelay(@PathVariable String id) throws InterruptedException {
        // 用于测试熔断/限流，制造延迟
        Thread.sleep(2000);
        Map<String, Object> m = new HashMap<>();
        m.put("id", id);
        m.put("name", "DelayedUser-" + id);
        return m;
    }
}
