package com.example.bankcards.util;

import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = CardGenerationService.class)
public interface CardMapper {

    @Mapping(
            target = "maskedNumber",
            source = "numberCard",
            qualifiedByName = "maskCardNumber"
    )
    CardResponse entityToResponse(Card card);
}
