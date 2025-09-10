package com.github.FabioLutz.dto;

import java.util.List;

public record BoardDetailsDto(
        Long id,
        String name,
        List<BoardColumnsDto> boardColumnsDtos
) {
}
