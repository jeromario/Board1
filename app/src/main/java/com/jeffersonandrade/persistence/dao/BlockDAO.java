package com.jeffersonandrade.persistence.dao;

import java.sql.Connection;
import java.sql.SQLException;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BlockDAO {

    private final Connection connection;

    public void blockCard(long cardId, String blockReason) throws SQLException {
        var sql = "INSERT INTO BLOCKS (cards_id, block_reason) VALUES (?, ?)";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, cardId);
            preparedStatement.setString(2, blockReason);
            preparedStatement.execute();
        }
    }

    public void unblockCard(String unblockReason, long cardId) throws SQLException {
        var sql = "UPDATE BLOCKS SET unblocked_at = CURRENT_TIMESTAMP, unblock_reason = ? WHERE cards_id = ? AND unblocked_at IS NULL";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, unblockReason);
            preparedStatement.setLong(2, cardId);
            preparedStatement.executeUpdate();
        }
    }

}
