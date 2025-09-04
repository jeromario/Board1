package com.jeffersonandrade.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import com.jeffersonandrade.dto.BoardDetailsDTO;
import com.jeffersonandrade.persistence.dao.BoardColumnDAO;
import com.jeffersonandrade.persistence.dao.BoardDAO;
import com.jeffersonandrade.persistence.entity.BoardEntity;

import lombok.AllArgsConstructor;


@AllArgsConstructor
public class BoardQueryService {

    private final Connection connection;

    public Optional<BoardEntity> findById(final Long id) throws SQLException {
        var dao = new BoardDAO(connection);
        var daoBoardColumn = new BoardColumnDAO(connection);
        var optional = dao.findById(id);
        if (optional.isPresent()) {
            var board = optional.get();
            board.setBoardColumns(daoBoardColumn.findByBoardId(id));
            return Optional.of(board);
        }
        return Optional.empty();
    }

    public Optional<BoardDetailsDTO> showBoardDetails(final Long id) throws SQLException {
        var optionalBoard = findById(id);
        var daoBoardColumn = new BoardColumnDAO(connection);
        if (optionalBoard.isPresent()) {
            var board = optionalBoard.get();
            var columns = daoBoardColumn.findByBoardIdWithDetails(board.getId());
            var dto = new BoardDetailsDTO(board.getId(), board.getName(), columns);
            return Optional.of(dto);
            
        }
        return Optional.empty();
    }

}
