package com.basic.expensecalculatorbackend.data.model.entities;

import com.basic.expensecalculatorbackend.data.enums.PaymentTypeEnum;
import com.basic.expensecalculatorbackend.data.enums.TransactionTypeEnum;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "transactions")
public class TransactionsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cycle_id")
    private CyclesEntity cycle;

    @Column(name = "amount_paise")
    private Long amountPaise;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private TransactionTypeEnum type;

    @Column(name = "category")
    private String category;

    @Column(name = "merchant")
    private String merchant;

    @Column(name = "method")
    @Enumerated(EnumType.STRING)
    private PaymentTypeEnum method;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "time")
    private LocalTime time;

    @Column(name = "note")
    private String note;

    @Column(name = "allocation_id")
    private Long allocationId;

    @Column(name = "planned_id", nullable = true)
    private Long plannedId;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public TransactionsEntity() {
    }

    public TransactionsEntity(CyclesEntity cycle, Long amountPaise, TransactionTypeEnum type, String category,
            String merchant, PaymentTypeEnum method, LocalDate date, LocalTime time, String note, Long allocationId,
            Long plannedId) {
        this.cycle = cycle;
        this.amountPaise = amountPaise;
        this.type = type;
        this.category = category;
        this.merchant = merchant;
        this.method = method;
        this.date = date;
        this.time = time;
        this.note = note;
        this.allocationId = allocationId;
        this.plannedId = plannedId;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public CyclesEntity getCycle() {
        return cycle;
    }

    public void setCycle(CyclesEntity cycle) {
        this.cycle = cycle;
    }

    public Long getAmountPaise() {
        return amountPaise;
    }

    public void setAmountPaise(Long amountPaise) {
        this.amountPaise = amountPaise;
    }

    public TransactionTypeEnum getType() {
        return type;
    }

    public void setType(TransactionTypeEnum type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getMerchant() {
        return merchant;
    }

    public void setMerchant(String merchant) {
        this.merchant = merchant;
    }

    public PaymentTypeEnum getMethod() {
        return method;
    }

    public void setMethod(PaymentTypeEnum method) {
        this.method = method;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Long getAllocationId() {
        return allocationId;
    }

    public void setAllocationId(Long allocationId) {
        this.allocationId = allocationId;
    }

    public Long getPlannedId() {
        return plannedId;
    }

    public void setPlannedId(Long plannedId) {
        this.plannedId = plannedId;
    }
}
