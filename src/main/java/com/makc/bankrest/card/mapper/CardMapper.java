package com.makc.bankrest.card.mapper;

import com.makc.bankrest.card.dto.CardBalanceResponse;
import com.makc.bankrest.card.dto.CardResponse;
import com.makc.bankrest.card.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(target = "status", expression = "java(card.getStatus().name())")
    @Mapping(target = "userId", expression = "java(card.getUser().getId())")
    CardResponse toResponse(Card card);

    @Mapping(target = "cardId", source = "id")
    @Mapping(target = "status", expression = "java(card.getStatus().name())")
    CardBalanceResponse toBalanceResponse(Card card);
}