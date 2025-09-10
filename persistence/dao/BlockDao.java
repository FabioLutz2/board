package com.github.FabioLutz.persistence.dao;

import com.github.FabioLutz.persistence.converter.OffsetDateTimeConverter;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.OffsetDateTime;

@AllArgsConstructor
public class BlockDao {
    private final Connection connection;

    public void block(final String reason, final Long cardId) throws SQLException {
        String sql = "INSERT INTO Blocks (blocked_at, block_reason, card_id) VALUES (?, ?, ?);";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setTimestamp(i++, OffsetDateTimeConverter.toTimestamp(OffsetDateTime.now()));
            statement.setString(i++, reason);
            statement.setLong(i, cardId);
            statement.executeUpdate();
        }
    }

    public void unblock(final String reason, final Long cardId) throws SQLException {
        String sql =
                "UPDATE Blocks SET unblock_at = ?, unblocked_reason = ? WHERE card_id = ? AND unblocked_reason IS NULL;";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setTimestamp(i++, OffsetDateTimeConverter.toTimestamp(OffsetDateTime.now()));
            statement.setString(i++, reason);
            statement.setLong(i, cardId);
            statement.executeUpdate();
        }
    }
}
