package com.example.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "wallet-service", url = "http://localhost:8083")
public interface WalletClient {

    @PostMapping("/wallet/deduct")
    boolean deductAmount(@RequestParam Long userId,
                         @RequestParam double amount);
}

