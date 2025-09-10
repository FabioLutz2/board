package com.github.FabioLutz.dto;

import com.github.FabioLutz.persistence.entity.BoardColumnsKindEnum;

public record BoardColumnInfoDto(
        Long id,
        int order,
        BoardColumnsKindEnum kind
) {
}
