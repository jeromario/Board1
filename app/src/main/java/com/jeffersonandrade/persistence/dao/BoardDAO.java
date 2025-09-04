package com.jeffersonandrade.persistence.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import com.jeffersonandrade.persistence.entity.BoardEntity;
import com.mysql.cj.jdbc.StatementImpl;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BoardDAO {

    private final Connection connection;

    public BoardEntity insert(final BoardEntity board) throws SQLException {
        // Implementation to insert a new board into the database
        var sql = "INSERT INTO BOARDS (name) VALUES (?)";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, board.getName());
            preparedStatement.executeUpdate();
            if (preparedStatement instanceof StatementImpl impl) {
                board.setId(impl.getLastInsertID());
                
            }
            
            
            return board;
        }
    }

    public void delete(final Long id) throws SQLException {
        // Implementation to delete a board by its ID in the database
        var sql = "DELETE FROM BOARDS WHERE id = ?";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            preparedStatement.executeUpdate();
        }
    }

    public Optional<BoardEntity> findById(final Long id) throws SQLException {
        // Implementation to find a board by its ID in the database
        var sql = "SELECT id, name FROM BOARDS WHERE id = ?";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            var resultSet = preparedStatement.executeQuery();
        
            if (resultSet.next()) {
                var board = new BoardEntity();
                board.setId(resultSet.getLong("id"));
                board.setName(resultSet.getString("name"));
                return Optional.of(board);
            }
            return Optional.empty();
        }
    }

    public boolean exists(final Long id) throws SQLException {
        // Implementation to check if a board with the given ID exists in the database
        var sql = "SELECT 1 FROM BOARDS WHERE id = ?";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            preparedStatement.executeQuery();
            return preparedStatement.getResultSet().next();
            
        }

        
    }

}
