package com.basic.expensecalculatorbackend.mapper;

import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionRequest;
import com.basic.expensecalculatorbackend.data.model.dtos.transactions.TransactionResponse;
import com.basic.expensecalculatorbackend.data.model.entities.CyclesEntity;
import com.basic.expensecalculatorbackend.data.model.entities.TransactionsEntity;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionsEntity toEntity(
            TransactionRequest request,
            CyclesEntity cycle,
            TransactionsEntity existingEntity
    ) {
        if (existingEntity == null) {
            existingEntity = new TransactionsEntity();
        }

        existingEntity.setCycle(cycle);
        existingEntity.setAmountPaise(request.getAmountPaise());
        existingEntity.setType(request.getType());
        existingEntity.setCategory(request.getCategory());
        existingEntity.setMerchant(request.getMerchant());
        existingEntity.setMethod(request.getMethod());
        existingEntity.setDate(request.getDate());
        existingEntity.setTime(request.getTime());
        existingEntity.setNote(request.getNote());
        existingEntity.setAllocationId(request.getAllocationId());
        existingEntity.setPlannedId(request.getPlannedId());

        return existingEntity;
    }

    public TransactionResponse toResponse(TransactionsEntity entity) {
        TransactionResponse response = new TransactionResponse();
        response.setId(entity.getId());
        response.setCycleId(entity.getCycle() != null ? entity.getCycle().getId() : null);
        response.setAmountPaise(entity.getAmountPaise());
        response.setType(entity.getType());
        response.setCategory(entity.getCategory());
        response.setMerchant(entity.getMerchant());
        response.setMethod(entity.getMethod());
        response.setDate(entity.getDate());
        response.setTime(entity.getTime());
        response.setNote(entity.getNote());
        response.setAllocationId(entity.getAllocationId());
        response.setPlannedId(entity.getPlannedId());
        return response;
    }
}
