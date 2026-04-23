package com.makc.bankrest.transfer.mapper;

import com.makc.bankrest.transfer.dto.TransferResponse;
import com.makc.bankrest.transfer.entity.Transfer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface TransferMapper {

    @Mapping(target = "transferId", source = "transfer.id")
    @Mapping(target = "fromCardId", source = "transfer.fromCard.id")
    @Mapping(target = "fromMaskedNumber", source = "transfer.fromCard.maskedNumber")
    @Mapping(target = "toCardId", source = "transfer.toCard.id")
    @Mapping(target = "toMaskedNumber", source = "transfer.toCard.maskedNumber")
    @Mapping(target = "amount", source = "transfer.amount")
    @Mapping(target = "createdAt", source = "transfer.createdAt")
    @Mapping(target = "sourceBalanceAfterTransfer", source = "sourceBalanceAfterTransfer")
    @Mapping(target = "destinationBalanceAfterTransfer", source = "destinationBalanceAfterTransfer")
    TransferResponse toResponse(
            Transfer transfer,
            BigDecimal sourceBalanceAfterTransfer,
            BigDecimal destinationBalanceAfterTransfer
    );
}