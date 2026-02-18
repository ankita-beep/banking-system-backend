package com.ankita.banking.controller;

import com.ankita.banking.dto.response.AccountResponse;
import com.ankita.banking.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount() {
        return ResponseEntity.ok(accountService.createAccount());
    }

    @GetMapping("/balance")
    public ResponseEntity<AccountResponse> getBalance() {
        return ResponseEntity.ok(accountService.getBalance());
    }
}
