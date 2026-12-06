package com.data.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fees")
public class FeeController {

    @Value("${app.small-order-limit:200}")
    private BigDecimal smallOrderLimit;

    @Value("${app.small-order-fee:30}")
    private BigDecimal smallOrderFee;

    @GetMapping
    public Map<String, BigDecimal> fees() {
        return Map.of("smallOrderLimit", smallOrderLimit, "smallOrderFee", smallOrderFee);
    }
}
