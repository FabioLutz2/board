package com.github.FabioLutz.service;

import com.github.FabioLutz.persistence.dao.BoardColumnsDao;
import com.github.FabioLutz.persistence.entity.BoardColumnsEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class BoardColumnsQueryService {
    private final Connection connection;

    public Optional<BoardColumnsEntity> findById(final Long id) throws SQLException {
        BoardColumnsDao boardColumnsDao = new BoardColumnsDao(connection);
        return boardColumnsDao.findById(id);
    }
}
