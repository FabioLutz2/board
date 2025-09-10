package com.github.FabioLutz.service;

import com.github.FabioLutz.dto.BoardColumnsDto;
import com.github.FabioLutz.dto.BoardDetailsDto;
import com.github.FabioLutz.persistence.dao.BoardColumnsDao;
import com.github.FabioLutz.persistence.dao.BoardDao;
import com.github.FabioLutz.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class BoardQueryService {
    private final Connection connection;

    public Optional<BoardEntity> findById(final Long id) throws SQLException {
        BoardDao boardDao = new BoardDao(connection);
        BoardColumnsDao boardColumnsDao = new BoardColumnsDao(connection);
        Optional<BoardEntity> optionalBoard = boardDao.findById(id);

        if (optionalBoard.isPresent()) {
            BoardEntity board = optionalBoard.get();
            board.setBoardColumns(boardColumnsDao.findByBoardId(board.getId()));

            return Optional.of(board);
        }

        return Optional.empty();
    }

    public Optional<BoardDetailsDto> showBoardDetails(final Long id) throws SQLException {
        BoardDao dao = new BoardDao(connection);
        BoardColumnsDao boardColumnsDao = new BoardColumnsDao(connection);
        Optional<BoardEntity> optionalBoard = dao.findById(id);

        if (optionalBoard.isPresent()) {
            BoardEntity board = optionalBoard.get();

            List<BoardColumnsDto> boardColumnsDtos = boardColumnsDao.findByBoardIdWithDetails(board.getId());
            BoardDetailsDto boardDetailsDto = new BoardDetailsDto(board.getId(), board.getName(), boardColumnsDtos);

            return Optional.of(boardDetailsDto);
        }

        return Optional.empty();
    }
}
