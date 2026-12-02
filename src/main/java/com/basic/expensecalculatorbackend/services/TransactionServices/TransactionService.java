package com.basic.expensecalculatorbackend.services.TransactionServices;

import com.basic.expensecalculatorbackend.data.enums.TransactionTypeEnum;
import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionFilterRequest;
import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionRequest;
import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionResponse;
import com.basic.expensecalculatorbackend.data.model.entities.CyclesEntity;
import com.basic.expensecalculatorbackend.data.model.entities.TransactionsEntity;
import com.basic.expensecalculatorbackend.mapper.TransactionMapper;
import com.basic.expensecalculatorbackend.repositories.CycleRepository;
import com.basic.expensecalculatorbackend.repositories.PlanAllocationRepository;
import com.basic.expensecalculatorbackend.repositories.TransactionsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

@Service
public class TransactionService {

    private final TransactionMapper transactionMapper;
    private final CycleRepository cycleRepository;
    private final TransactionsRepository transactionsRepository;
    private final PlanAllocationRepository planAllocationRepository;

    public TransactionService(TransactionMapper transactionMapper, CycleRepository cycleRepository,
            TransactionsRepository transactionsRepository, PlanAllocationRepository planAllocationRepository) {
        this.transactionMapper = transactionMapper;
        this.cycleRepository = cycleRepository;
        this.transactionsRepository = transactionsRepository;
        this.planAllocationRepository = planAllocationRepository;
    }

    @Transactional
    public TransactionResponse addTransaction(TransactionRequest transactionRequest) {
        CyclesEntity currentCycle = cycleRepository.findById(transactionRequest.getCycleId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cycle with CycleId " + transactionRequest.getCycleId() + " is not present"));

        if (transactionRequest.getAllocationId() != null &&
                !planAllocationRepository.existsById(transactionRequest.getAllocationId())) {
            throw new IllegalArgumentException(
                    "Plan allocation with ID " + transactionRequest.getAllocationId() + " is not present");
        }

        if (transactionRequest.getDate() == null) {
            transactionRequest.setDate(LocalDate.now());
        }

        if (transactionRequest.getTime() == null) {
            transactionRequest.setTime(LocalTime.now());
        }

        TransactionsEntity transactionsEntity = transactionsRepository.save(
                transactionMapper.toEntity(transactionRequest, currentCycle, null));

        return transactionMapper.toResponse(transactionsEntity);
    }

    public BigDecimal calculateSpent(CyclesEntity cycle) {
        if (cycle == null || cycle.getId() == null) {
            return BigDecimal.ZERO;
        }

        List<TransactionsEntity> txs = transactionsRepository.findByCycleId(cycle.getId());
        long netSpentPaise = txs.stream()
                .filter(t -> t.getAllocationId() == null) // Variable spending only
                .mapToLong(t -> {
                    long amount = t.getAmountPaise() != null ? t.getAmountPaise() : 0L;
                    if (t.getType() == TransactionTypeEnum.EXPENSE) {
                        return amount;
                    } else if (t.getType() == TransactionTypeEnum.REFUND) {
                        return -amount;
                    }
                    return 0L; // INCOME and TRANSFER don't count towards variable spending
                })
                .sum();

        return BigDecimal.valueOf(Math.max(0, netSpentPaise));
    }

    public List<TransactionResponse> getTransactionsByCycleId(Long cycleId, TransactionFilterRequest filter) {
        if (!cycleRepository.existsById(cycleId)) {
            throw new IllegalArgumentException("Cycle with ID " + cycleId + " is not present");
        }

        // If no filter is passed, initialize an empty one
        if (filter == null) {
            filter = new TransactionFilterRequest();
        }

        // Clean up empty search string
        String search = (filter.getSearch() != null && !filter.getSearch().isBlank())
                ? filter.getSearch().trim()
                : null;

        String category = (filter.getCategory() != null && !filter.getCategory().isBlank())
                ? filter.getCategory().trim()
                : null;

        return transactionsRepository.findByFilters(
                cycleId,
                filter.getType() != null ? filter.getType() : null,
                category,
                filter.getStartDate() != null ? filter.getStartDate() : null,
                filter.getEndDate() != null ? filter.getEndDate() : null,
                search).stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    public TransactionResponse getTransactionById(Long transactionId) {
        return transactionsRepository.findById(transactionId)
                .map(transactionMapper::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    @Transactional
    public TransactionResponse updateTransactionById(Long transactionId, TransactionRequest transactionRequest) {
        TransactionsEntity existing = transactionsRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        if (transactionRequest.getAllocationId() != null &&
                !planAllocationRepository.existsById(transactionRequest.getAllocationId())) {

            throw new IllegalArgumentException(
                    "Plan allocation with ID " + transactionRequest.getAllocationId() + " is not present");
        }

        // Update Cycle if moving b/w cycles
        if (transactionRequest.getCycleId() != null
                && !transactionRequest.getCycleId().equals(existing.getCycle().getId())) {
            CyclesEntity newCycle = cycleRepository.findById(transactionRequest.getCycleId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Cycle with CycleId " + transactionRequest.getCycleId() + " is not present"));
            existing.setCycle(newCycle);
        }

        // Amount and Type validation
        if (transactionRequest.getAmountPaise() != null) {
            if (transactionRequest.getAmountPaise() <= 0) {
                throw new IllegalArgumentException("Amount paise must be greater than zero");
            }
            existing.setAmountPaise(transactionRequest.getAmountPaise());
        }

        if (transactionRequest.getType() != null) {
            existing.setType(transactionRequest.getType());
        }

        // MetaData Fields
        if (transactionRequest.getCategory() != null)
            existing.setCategory(transactionRequest.getCategory());
        if (transactionRequest.getMerchant() != null)
            existing.setMerchant(transactionRequest.getMerchant());
        if (transactionRequest.getMethod() != null)
            existing.setMethod(transactionRequest.getMethod());
        if (transactionRequest.getDate() != null)
            existing.setDate(transactionRequest.getDate());
        if (transactionRequest.getTime() != null)
            existing.setTime(transactionRequest.getTime());
        if (transactionRequest.getNote() != null)
            existing.setNote(transactionRequest.getNote());

        // Allocation link (can be updated or unlinked)
        existing.setAllocationId(
                Objects.nonNull(transactionRequest.getAllocationId()) ? transactionRequest.getAllocationId()
                        : existing.getAllocationId());
        existing.setPlannedId(Objects.nonNull(transactionRequest.getPlannedId()) ? transactionRequest.getPlannedId()
                : existing.getPlannedId());

        TransactionsEntity saved = transactionsRepository.save(existing);
        return transactionMapper.toResponse(saved);
    }

    @Transactional
    public void deleteTransactionById(Long transactionId) {
        if (!transactionsRepository.existsById(transactionId)) {
            throw new IllegalArgumentException("Transaction with id " + transactionId + " does not exist");
        }
        transactionsRepository.deleteById(transactionId);
    }
}
