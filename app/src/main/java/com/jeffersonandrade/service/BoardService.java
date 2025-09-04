package com.jeffersonandrade.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.jeffersonandrade.persistence.dao.BoardColumnDAO;
import com.jeffersonandrade.persistence.dao.BoardDAO;
import com.jeffersonandrade.persistence.entity.BoardEntity;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BoardService {

    private final Connection connection;

    public BoardEntity insert(final BoardEntity board) throws SQLException {
        var dao = new BoardDAO(connection);
        var BoardColumnDAO = new BoardColumnDAO(connection);
        try {
            var newBoard = dao.insert(board);
            for (var column : board.getBoardColumns()) {
                column.setBoard(newBoard); // Set the board reference in each column
                BoardColumnDAO.insert(column);
            }
            connection.commit();
            
            return newBoard;
        } catch (SQLException e) {
            connection.rollback();
            throw e; 
        }
    }

    public boolean delete(final Long id) throws SQLException{
        var dao = new BoardDAO(connection);
        try {
            if (!dao.exists(id)) {
            return false;
            }
            dao.delete(id);
            connection.commit();
            return true;
        } catch (SQLException e) {
            connection.rollback();
            throw e; 
            
        }
        
    }

}
