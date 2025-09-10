package com.github.FabioLutz.dto;

import com.github.FabioLutz.persistence.entity.BoardColumnsKindEnum;

public record BoardColumnsDto(
        Long id,
        String name,
        BoardColumnsKindEnum kind,
        int cardsAmount
) {
}
