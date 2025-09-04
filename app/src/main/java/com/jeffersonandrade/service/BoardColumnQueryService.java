package com.jeffersonandrade.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import com.jeffersonandrade.persistence.dao.BoardColumnDAO;
import com.jeffersonandrade.persistence.entity.BoardColumnEntity;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BoardColumnQueryService {

    private final Connection connection;

    public Optional<BoardColumnEntity> findById(final Long id) throws SQLException {
        var dao = new BoardColumnDAO(connection);
        var optional = dao.findById(id);
        if (optional.isPresent()) {
            var column = optional.get();
            
            return Optional.of(column);
        }
        return Optional.empty();
    }
 
}
