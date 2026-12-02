package com.basic.expensecalculatorbackend.data.model.dtos.transactions;


import com.basic.expensecalculatorbackend.data.enums.TransactionTypeEnum;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class TransactionFilterRequest {
        private TransactionTypeEnum type;
        private String category;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate startDate;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate endDate;

        private String search;
}
