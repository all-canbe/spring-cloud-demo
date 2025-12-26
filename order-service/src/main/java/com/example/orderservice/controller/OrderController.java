package com.example.orderservice.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.example.orderservice.client.UserClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final UserClient userClient;

    public OrderController(UserClient userClient){
        this.userClient = userClient;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable String id){
        Map<String,Object> user = userClient.getUser(id);
        Map<String,Object> resp = new HashMap<>();
        resp.put("orderId", id);
        resp.put("user", user);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/with-protection/{id}")
    @SentinelResource(value = "order_get_user_protected", blockHandler = "handleBlock")
    public ResponseEntity<?> getOrderWithProtection(@PathVariable String id){
        // 调用可能慢的接口，供 Sentinel 流控/降级测试
        Map<String,Object> user = userClient.getUserWithDelay(id);
        Map<String,Object> resp = new HashMap<>();
        resp.put("orderId", id);
        resp.put("user", user);
        return ResponseEntity.ok(resp);
    }

    // blockHandler 方法签名需要与原方法匹配，并额外接收 BlockException
    public ResponseEntity<?> handleBlock(String id, BlockException ex){
        Map<String,Object> fallback = new HashMap<>();
        fallback.put("orderId", id);
        fallback.put("user", Map.of("id", id, "name", "rate-limited"));
        return ResponseEntity.ok(fallback);
    }
}
