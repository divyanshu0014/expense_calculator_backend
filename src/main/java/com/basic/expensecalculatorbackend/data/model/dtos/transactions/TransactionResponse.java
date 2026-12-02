package com.basic.expensecalculatorbackend.data.model.dtos.transactions;

import com.basic.expensecalculatorbackend.data.enums.PaymentTypeEnum;
import com.basic.expensecalculatorbackend.data.enums.TransactionTypeEnum;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TransactionResponse {
    private Long id;
    private Long cycleId;
    private Long amountPaise;
    private TransactionTypeEnum type;    //Type of transaction Expense, Refund etc.
    private String category;             //Groceries, Rent, Dining etc.
    private String merchant;             //Name of the store or service provider
    private PaymentTypeEnum method;      //Upi, Cash etc
    private LocalDate date;
    private LocalTime time;
    private String note;
    private Long allocationId;           //Id of the allocation this transaction belongs to
    private Long plannedId;              //Long, nullable: set if this settled a planned purchase
}
