package com.jeffersonandrade.persistence.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static java.util.Objects.nonNull;
import com.jeffersonandrade.dto.BoardColumnDTO;
import com.jeffersonandrade.persistence.entity.BoardColumnEntity;
import com.jeffersonandrade.persistence.entity.BoardColumnKindEnum;
import com.jeffersonandrade.persistence.entity.CardEntity;
import com.mysql.cj.jdbc.StatementImpl;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BoardColumnDAO {

    private final Connection connection;

    public BoardColumnEntity insert(final BoardColumnEntity boardColumn) throws SQLException {
        // Implementation for inserting a board column into the database
        // This would typically involve preparing a SQL statement and executing it
        var sql = "INSERT INTO BOARDS_COLUMNS (name, `order`, kind, board_id) VALUES (?, ?, ?, ?)";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, boardColumn.getName());
            preparedStatement.setInt(2, boardColumn.getOrder());
            preparedStatement.setString(3, boardColumn.getKind().name());
            preparedStatement.setLong(4, boardColumn.getBoard().getId()); // Assuming BoardColumnEntity has a boardId field

            preparedStatement.executeUpdate();
            if (preparedStatement instanceof StatementImpl impl) {
                boardColumn.setId(impl.getLastInsertID());
            }
            return boardColumn;
        }
        
    }

    public List<BoardColumnEntity> findByBoardId(Long boardId) throws SQLException {
        // Implementation to find all board columns by board ID
        var sql =
            """      
            SELECT bc.id, bc.name, bc.`order`, bc.kind,
                c.id, c.title, c.description FROM BOARDS_COLUMNS bc
                LEFT JOIN CARDS c ON c.boards_columns_id = bc.id
                WHERE bc.board_id = ?
            """;
        //var sql = "SELECT id, name, `order`, kind FROM BOARDS_COLUMNS WHERE board_id = ?";
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, boardId);
            var resultSet = preparedStatement.executeQuery();
            List<BoardColumnEntity> columns = new ArrayList<>();
            while (resultSet.next()) {
                var column = new BoardColumnEntity();
                column.setId(resultSet.getLong("bc.id"));
                column.setName(resultSet.getString("bc.name"));
                column.setOrder(resultSet.getInt("bc.order"));
                column.setKind(BoardColumnKindEnum.findByName(resultSet.getString("bc.kind")));
                if (nonNull(resultSet.getLong("c.id"))) {
                    var card = new CardEntity();
                    card.setId(resultSet.getLong("c.id"));
                    card.setTitle(resultSet.getString("c.title"));
                    card.setDescription(resultSet.getString("c.description"));
                    card.setBoardColumn(column);
                    column.getCards().add(card);
                }
                
                columns.add(column);
            }
            return columns;
        } 
    }

    public List<BoardColumnDTO> findByBoardIdWithDetails(Long boardId) throws SQLException {
        List<BoardColumnDTO> dtos = new ArrayList<>();
        var sql = 
                """
                SELECT  bc.id, bc.name,
                        bc.`order`, bc.kind,
                        (SELECT COUNT(c.id) FROM CARDS c WHERE c.boards_columns_id = bc.id) cards_amount
                    FROM BOARDS_COLUMNS bc
                WHERE bc.board_id = ?
                ORDER BY bc.`order`;
                       
                """;
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, boardId);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                var dto = new BoardColumnDTO(
                        resultSet.getLong("bc.id"),
                        resultSet.getString("bc.name"),
                        resultSet.getInt("bc.order"),
                        BoardColumnKindEnum.findByName(resultSet.getString("bc.kind")),
                        resultSet.getInt("cards_amount")
                );
                dtos.add(dto);
            }
            return dtos;
        }
    }

    public Optional<BoardColumnEntity> findById(Long id) throws SQLException {
        // Implementation to find all board columns by board ID
        var sql = 
            """
                SELECT bc.name, bc.`order`, bc.kind, c.id, c.title, c.description FROM BOARDS_COLUMNS bc 
                LEFT JOIN CARDS c ON c.boards_columns_id = bc.id 
                WHERE bc.id = ?
            """;
        
        
        try (var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                var column = new BoardColumnEntity();
                column.setId(id);
                column.setName(resultSet.getString("bc.name"));
                column.setOrder(resultSet.getInt("bc.order"));
                column.setKind(BoardColumnKindEnum.findByName(resultSet.getString("bc.kind")));
                
                do{
                    if (!(nonNull(resultSet.getLong("c.id")))){ 
                        break;
                        
                    }
                    var card = new CardEntity();
                    card.setId(resultSet.getLong("c.id"));
                    card.setTitle(resultSet.getString("c.title"));
                    card.setDescription(resultSet.getString("c.description"));
                            
                    
                    column.getCards().add(card);
                }while (resultSet.next());
            
                return Optional.of(column);
            }
        
             
            return Optional.empty();
        
        } 
    }


}

