package com.github.FabioLutz.service;

import com.github.FabioLutz.persistence.dao.BoardColumnsDao;
import com.github.FabioLutz.persistence.dao.BoardDao;
import com.github.FabioLutz.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;

@AllArgsConstructor
public class BoardService {
    private final Connection connection;

    public BoardEntity insert(final BoardEntity entity) throws SQLException {
        BoardDao dao = new BoardDao(connection);
        BoardColumnsDao boardColumnsDao = new BoardColumnsDao(connection);

        try {
            dao.insert(entity);
            var columns = entity.getBoardColumns().stream().map(c -> {
                c.setBoard(entity);
                return c;
            }).toList();
            for (var column : columns) {
                boardColumnsDao.insert(column);
            }
            connection.commit();
        } catch (SQLException sqlException) {
            connection.rollback();
            throw sqlException;
        }

        return entity;
    }

    public boolean delete(final Long id) throws SQLException {
        BoardDao dao = new BoardDao(connection);

        try {
            if (!dao.exists(id)) {
                return false;
            }

            dao.delete(id);
            connection.commit();
            return true;
        } catch (SQLException sqlException) {
            connection.rollback();
            throw sqlException;
        }
    }
}
