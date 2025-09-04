package com.jeffersonandrade.persistence.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import static java.util.Objects.nonNull;
import java.util.Optional;

import com.jeffersonandrade.dto.CardDetailsDTO;
import com.jeffersonandrade.persistence.entity.CardEntity;
import com.mysql.cj.jdbc.StatementImpl;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CardDAO {

    private final Connection connection;

    public CardEntity insert(final CardEntity card) throws SQLException {
        
        var sql = 
            """
                INSERT INTO CARDS (title, description, boards_columns_id) 
                VALUES (?, ?, ?)
            """;

        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, card.getTitle());
            preparedStatement.setString(2, card.getDescription());
            preparedStatement.setLong(3, card.getBoardColumn().getId());
            preparedStatement.executeUpdate();

            if (preparedStatement instanceof StatementImpl impl) {
                card.setId(impl.getLastInsertID());
                
            }
        }
        return card;
    }

    public Optional<CardDetailsDTO> findById(final Long id) throws SQLException {
        // Implementation to find a card by ID
        var sql = 
            """
                SELECT c.id, c.title, c.description, b.blocked_at, b.block_reason,
                       (SELECT COUNT(sub_b.id) FROM BLOCKS sub_b WHERE sub_b.cards_id = c.id) blocks_amount, 
                       c.boards_columns_id, bc.name 
                FROM CARDS c 
                LEFT JOIN BLOCKS b ON b.cards_id = c.id AND b.unblocked_at IS NULL
                INNER JOIN BOARDS_COLUMNS bc ON c.boards_columns_id = bc.id 
                WHERE c.id = ?
            """;

        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                var dto = new CardDetailsDTO(
                    resultSet.getLong("c.id"),
                    resultSet.getString("c.title"),
                    resultSet.getString("c.description"),
                    nonNull(resultSet.getString("b.block_reason")),
                    resultSet.getObject("b.blocked_at", OffsetDateTime.class),
                    resultSet.getString("b.block_reason"),
                    resultSet.getInt("blocks_amount"),
                    resultSet.getLong("c.boards_columns_id"),
                    resultSet.getString("bc.name")
                    
                );
                return Optional.of(dto);
            }
            return Optional.empty();
        } 
       
    }

    public void moveToColumn(final Long columnId, final Long cardId) throws SQLException {
        var sql = 
            """
                UPDATE CARDS SET boards_columns_id = ? WHERE id = ?
            """;

        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, columnId);
            preparedStatement.setLong(2, cardId);
            preparedStatement.executeUpdate();
        }
    }

    

    

}
