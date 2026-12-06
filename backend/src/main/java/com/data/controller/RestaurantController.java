package com.data.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.data.dto.RestaurantResponse;
import com.data.service.RestaurantService;


@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService service;

    @GetMapping
    public List<RestaurantResponse> list(@RequestParam(required = false) Long category,
            @RequestParam(required = false) String q) {
        return service.list(category, q);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        RestaurantResponse r = service.get(id);
        if (r == null) {
            return new ResponseEntity<>(Map.of("message", "Restaurant not found"), HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(r);
    }
}
