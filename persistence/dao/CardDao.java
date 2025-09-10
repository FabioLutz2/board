package com.github.FabioLutz.persistence.dao;

import com.github.FabioLutz.dto.CardDetailsDto;
import com.github.FabioLutz.persistence.converter.OffsetDateTimeConverter;
import com.github.FabioLutz.persistence.entity.CardEntity;
import com.mysql.cj.jdbc.StatementImpl;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

@AllArgsConstructor
public class CardDao {
    private Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException {
        String sql = "INSERT INTO Cards (title, description, board_columns_id) VALUES (?, ?, ?);";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setString(i++, entity.getTitle());
            statement.setString(i++, entity.getDescription());
            statement.setLong(i, entity.getBoardColumns().getId());
            statement.executeUpdate();
            if (statement instanceof StatementImpl impl) {
                entity.setId(impl.getLastInsertID());
            }
        }

        return entity;
    }

    public void moveToColumn(final Long columnId, final Long cardId) throws SQLException {
        String sql = "UPDATE Cards SET board_columns_id = ? WHERE id = ?;";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setLong(i++, columnId);
            statement.setLong(i, cardId);
            statement.executeUpdate();
        }
    }

    public Optional<CardDetailsDto> findById(final Long id) throws SQLException {
        String sql = """
                     SELECT c.id, c.title, c.description, c.board_columns_id, b.blocked_at, b.block_reason, bc.name,
                     (SELECT COUNT(sub_b.id) FROM Blocks sub_b WHERE sub_b.card_id = c.id) block_amount FROM Cards c
                     LEFT JOIN Blocks b ON c.id = b.card_id AND b.unblock_at IS NULL
                     INNER JOIN Board_Columns bc ON bc.id = c.board_columns_id
                     WHERE c.id = ?;
                     """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeQuery();

            ResultSet resultSet = statement.getResultSet();
            if (resultSet.next()) {
                CardDetailsDto cardDetailsDto = new CardDetailsDto(
                        resultSet.getLong("c.id"),
                        resultSet.getString("c.title"),
                        resultSet.getString("c.description"),
                        Objects.nonNull(resultSet.getString("b.block_reason")),
                        OffsetDateTimeConverter.toOffsetDateTime(resultSet.getTimestamp("b.blocked_at")),
                        resultSet.getString("b.block_reason"),
                        resultSet.getInt("block_amount"),
                        resultSet.getLong("c.board_columns_id"),
                        resultSet.getString("bc.name")
                );
                return Optional.of(cardDetailsDto);
            }
        }
        return Optional.empty();
    }
}
