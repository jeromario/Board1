package com.jeffersonandrade.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.jeffersonandrade.dto.BoardColumnInfoDTO;
import com.jeffersonandrade.exception.CardBlockedException;
import com.jeffersonandrade.exception.CardFinishedException;
import com.jeffersonandrade.exception.EntityNotFoundException;
import com.jeffersonandrade.persistence.dao.BlockDAO;
import com.jeffersonandrade.persistence.dao.CardDAO;
import com.jeffersonandrade.persistence.entity.BoardColumnEntity;
import com.jeffersonandrade.persistence.entity.BoardColumnKindEnum;
import com.jeffersonandrade.persistence.entity.CardEntity;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CardService {

    private final Connection connection;

    public CardEntity insert(final CardEntity card) throws SQLException {

        try {
            var dao = new CardDAO(connection);
            dao.insert(card);
            connection.commit();
            return card;
            
        } catch (SQLException e) {
            connection.rollback();
            throw e;
            // TODO: handle exception
        }
    }

    public void moveToNextColumn(final Long cardId, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId)));
            if (dto.blocked()) {
                var message = "O card de id %s está bloqueado, é necessário desbloqueá-lo para mover".formatted(cardId);
                throw new CardBlockedException(message);
                
            }
            var currentColumn = boardColumnsInfo.stream()
                    .filter(info -> info.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado não pertence a nenhuma coluna do board"));
            if (currentColumn.kind() == BoardColumnKindEnum.FINAL) {
                throw new CardFinishedException("O card não pode ser movido, pois já está na coluna final");
                
            }
            var nextColumn = boardColumnsInfo.stream()
                    .filter(info -> info.order() == currentColumn.order() + 1)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Não existe coluna seguinte para o card de id %s".formatted(cardId)));
            dao.moveToColumn(nextColumn.id(), cardId);
             
            connection.commit();

        }catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    public void moveToCancelColumn(Long cardId, Long cancelColumnId, List<BoardColumnInfoDTO> boardColumnsInfoDTO) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId)));
            if (dto.blocked()) {
                var message = "O card de id %s está bloqueado, é necessário desbloqueá-lo para mover".formatted(cardId);
                throw new CardBlockedException(message);
                
            }
            var currentColumn = boardColumnsInfoDTO.stream()
                    .filter(info -> info.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado não pertence a nenhuma coluna do board"));
            if (currentColumn.kind() == BoardColumnKindEnum.FINAL) {
                throw new CardFinishedException("O card não pode ser cancelado, pois já está na coluna final");
                
            }
            boardColumnsInfoDTO.stream()
                    .filter(info -> info.order() == currentColumn.order() + 1)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card já está cancelado"));

            
            
            dao.moveToColumn(cancelColumnId, cardId);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    public void blockCard(long cardId, String blockReason, BoardColumnEntity boardColumn) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId)));
            boardColumn.getCards().stream()
                .filter(card -> card.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("O card de id %s não pertence a coluna %s".formatted(cardId, boardColumn.getId())));
            if (dto.blocked()) {
                var message = "O card de id %s já está bloqueado".formatted(cardId);
                throw new CardBlockedException(message);
                
            }
            if ((boardColumn.getKind() == BoardColumnKindEnum.FINAL) || (boardColumn.getKind() == BoardColumnKindEnum.CANCEL)) {
                var message = "O card não pode ser bloqueado, pois está na coluna do tipo %s".formatted(boardColumn.getKind());
                throw new IllegalStateException(message);
                
                
            }

            new BlockDAO(connection).blockCard(cardId, blockReason);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    public void unblockCard(long cardId, String unblockReason, BoardColumnEntity boardColumn)  throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId)));
            boardColumn.getCards().stream()
                .filter(card -> card.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("O card de id %s não pertence a coluna %s".formatted(cardId, boardColumn.getId())));
            if (!dto.blocked()) {
                var message = "O card de id %s já está desbloqueado".formatted(cardId);
                throw new IllegalStateException(message);
                
            }

            new BlockDAO(connection).unblockCard(unblockReason, cardId);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    

    

}
