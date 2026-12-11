package com.example.jpa.shop;

import com.example.jpa.shop.dto.CreateOrderRequest;
import com.example.jpa.shop.dto.OrderDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final BadOrderService badservice;
    private final GoodOrderService goodservice;


    public OrderController(BadOrderService badservice,
                           GoodOrderService goodservice) {
        this.badservice = badservice;
        this.goodservice = goodservice;
    }

    @GetMapping("/{id}/bad")
    public Order getBad(@PathVariable Long id) {
        return badservice.getOrderEntity(id); // при сериализации JSON упадёт!
    }

    @GetMapping("/{id}/good")
    public OrderDto getGood(@PathVariable Long id) {
        return goodservice.getOrder(id); // наружу — только DTO
    }

    @PostMapping
    public ResponseEntity<OrderDto> create(@RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goodservice.createDto(request));
    }
}