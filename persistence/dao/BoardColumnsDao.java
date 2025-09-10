package com.github.FabioLutz.persistence.dao;

import com.github.FabioLutz.dto.BoardColumnsDto;
import com.github.FabioLutz.persistence.entity.BoardColumnsEntity;
import com.github.FabioLutz.persistence.entity.BoardColumnsKindEnum;
import com.github.FabioLutz.persistence.entity.CardEntity;
import com.mysql.cj.jdbc.StatementImpl;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@AllArgsConstructor
public class BoardColumnsDao {
    private final Connection connection;

    public BoardColumnsEntity insert(final BoardColumnsEntity entity) throws SQLException {
        String sql = "INSERT INTO Board_Columns (name, `order`, kind, board_id) VALUES (?, ?, ?, ?);";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setString(i++, entity.getName());
            statement.setInt(i++, entity.getOrder());
            statement.setString(i++, entity.getKind().name());
            statement.setLong(i, entity.getBoard().getId());
            statement.executeUpdate();

            if (statement instanceof StatementImpl impl) {
                entity.setId(impl.getLastInsertID());
            }
            return entity;
        }
    }

    public List<BoardColumnsEntity> findByBoardId(final Long boardId) throws SQLException {
        List<BoardColumnsEntity> boardColumnsEntities = new ArrayList<>();
        String sql = "SELECT id, name, `order`, kind FROM Board_Columns WHERE board_id = ? ORDER BY `order`;";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, boardId);
            statement.executeQuery();

            ResultSet resultSet = statement.getResultSet();

            while (resultSet.next()) {
                BoardColumnsEntity boardColumns = new BoardColumnsEntity();
                boardColumns.setId(resultSet.getLong("id"));
                boardColumns.setName(resultSet.getString("name"));
                boardColumns.setKind(BoardColumnsKindEnum.findByName(resultSet.getString("kind")));
                boardColumnsEntities.add(boardColumns);
            }
        }
        return boardColumnsEntities;
    }

    public List<BoardColumnsDto> findByBoardIdWithDetails(final Long boardId) throws SQLException {
        List<BoardColumnsDto> boardColumnsDtos = new ArrayList<>();
        String sql = """
                     SELECT bc.id, bc.name, bc.kind,
                     (SELECT COUNT(c.id) FROM Cards c WHERE c.board_columns_id = bc.id) cards_amount
                     FROM Board_Columns bc WHERE board_id = ? ORDER BY `order`;
                     """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, boardId);
            statement.executeQuery();

            ResultSet resultSet = statement.getResultSet();

            while (resultSet.next()) {
                BoardColumnsDto boardColumnsDto = new BoardColumnsDto(
                        resultSet.getLong("bc.id"),
                        resultSet.getString("bc.name"),
                        BoardColumnsKindEnum.findByName(resultSet.getString("bc.kind")),
                        resultSet.getInt("cards_amount")
                );
                boardColumnsDtos.add(boardColumnsDto);
            }
            return boardColumnsDtos;
        }
    }

    public Optional<BoardColumnsEntity> findById(final Long boardId) throws SQLException {
        String sql = """
                     SELECT bc.name, bc.kind, c.id, c.title, c.description FROM Board_Columns bc
                     LEFT JOIN Cards c ON c.board_columns_id = bc.id
                     WHERE bc.id = ?;
                     """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, boardId);
            statement.executeQuery();

            ResultSet resultSet = statement.getResultSet();

            if (resultSet.next()) {
                BoardColumnsEntity boardColumn = new BoardColumnsEntity();
                boardColumn.setName(resultSet.getString("bc.name"));
                boardColumn.setKind(BoardColumnsKindEnum.findByName(resultSet.getString("bc.kind")));

                do {
                    CardEntity card = new CardEntity();

                    if (Objects.isNull(resultSet.getString("c.title")))
                        break;

                    card.setId(resultSet.getLong("c.id"));
                    card.setTitle(resultSet.getString("c.title"));
                    card.setDescription(resultSet.getString("c.description"));
                    boardColumn.getCards().add(card);

                } while (resultSet.next());

                return Optional.of(boardColumn);
            }
            return Optional.empty();
        }
    }
}
