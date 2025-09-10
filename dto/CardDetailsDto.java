package com.github.FabioLutz.dto;

import java.time.OffsetDateTime;

public record CardDetailsDto(
        Long id,
        String title,
        String description,
        boolean blocked,
        OffsetDateTime blockAt,
        String blockReason,
        int blockAmount,
        Long columnId,
        String columnName
) {
}
