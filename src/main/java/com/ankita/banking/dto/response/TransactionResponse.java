package com.ankita.banking.dto.response;

import com.ankita.banking.entity.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String fromAccountNumber;
    private String toAccountNumber;
    private LocalDateTime timestamp;
}
