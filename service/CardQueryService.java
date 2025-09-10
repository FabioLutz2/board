package com.github.FabioLutz.service;

import com.github.FabioLutz.dto.CardDetailsDto;
import com.github.FabioLutz.persistence.dao.CardDao;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class CardQueryService {
    private final Connection connection;

    public Optional<CardDetailsDto> findById(final Long id) throws SQLException {
        CardDao cardDao = new CardDao(connection);
        return cardDao.findById(id);
    }
}
