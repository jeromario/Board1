package com.jeffersonandrade.ui;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.sql.SQLException;
import java.util.Scanner;

import com.jeffersonandrade.dto.BoardColumnInfoDTO;
import com.jeffersonandrade.persistence.config.ConnectionConfig;
import com.jeffersonandrade.persistence.entity.BoardEntity;
import com.jeffersonandrade.persistence.entity.CardEntity;
import com.jeffersonandrade.service.BoardColumnQueryService;
import com.jeffersonandrade.service.BoardQueryService;
import com.jeffersonandrade.service.CardQueryService;
import com.jeffersonandrade.service.CardService;

import lombok.AllArgsConstructor;


@AllArgsConstructor
public class BoardMenu {

    private final BoardEntity board;
    private final Scanner scanner = new Scanner(System.in);
    //private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    public void execute() {
        try {
            System.out.printf("Bem-vindo ao board %s, selecione a operação desejada:\n", board.getId());
            var option = -1;
            while (true) {
                System.out.println("1 - Criar um card");
                System.out.println("2 - Mover um card");
                System.out.println("3 - Bloquear um card");
                System.out.println("4 - Desbloquear um card");
                System.out.println("5 - Cancelar um card");
                System.out.println("6 - Exibir board");
                System.out.println("7 - Exibir coluna com cards");
                System.out.println("8 - Exibir card");
                System.out.println("9 - Voltar ao menu principal");
                System.out.println("10 - Sair");
                option = scanner.nextInt();
                switch (option) {
                    case 1 -> createCard();
                    case 2 -> moveCardToNextColumn();
                    case 3 -> blockCard();
                    case 4 -> unblockCard();
                    case 5 -> cancelCard();
                    case 6 -> showBoard();
                    case 7 -> showColumn();
                    case 8 -> showCard();
                    case 9 -> {
                        System.out.println("Voltando ao menu principal...");
                        return;
                    }
                    case 10 -> {
                        System.out.println("Saindo do aplicativo...");
                        System.exit(0);
                    }
                    default -> System.out.println("Opção inválida, tente novamente.");
                }
                
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.exit(0);
        }
        

    }



    private void createCard() throws SQLException {
        var newCard = new CardEntity();
        
        scanner.nextLine(); // Consume the newline character left by nextInt()
        System.out.println("Informe o título do card:");
        newCard.setTitle(scanner.nextLine());
        //scanner.nextLine(); // Consume the newline character left by nextLong()
        System.out.println("Informe a descrição do card:");
        newCard.setDescription(scanner.nextLine());
        
        newCard.setBoardColumn(board.getInitialColumn());
                
        
        try (var connection = ConnectionConfig.getConnection()) {
            var card = new CardService(connection).insert(newCard);
            
            System.out.printf("Card %s criado com sucesso!\n", card.getTitle());
        }
        

    }

    private void moveCardToNextColumn() throws SQLException  {
        System.out.println("Informe o ID do card que deseja mover:");
        var cardId = scanner.nextLong();
        var boardColumnsInfo = board.getBoardColumns().stream()
                    .map(column -> new BoardColumnInfoDTO(
                        column.getId(),
                        column.getOrder(),
                        column.getKind()
                    )).toList();
        try (var connection = ConnectionConfig.getConnection()) {
            
            new CardService(connection).moveToNextColumn(cardId, boardColumnsInfo);
            System.out.printf("Card %d movido com sucesso!\n", cardId);
        }catch(RuntimeException e) {
            System.out.println(e.getMessage());
        }

    }

    private void blockCard() throws SQLException {
        var selectedId = getSelectedId();
        var boardColumn = board.getBoardColumns().stream()
                .filter(column -> column.getId().equals(selectedId))
                .findFirst().get();

               
        System.out.printf("Informe o ID do card da coluna %s que deseja bloquear:\n", boardColumn.getId());
        var cardId = scanner.nextLong();
        
        scanner.nextLine(); // Consume the newline character left by nextLong()
        System.out.println("Informe o motivo do bloqueio:");
        var blockReason = scanner.nextLine();
        try (var connection = ConnectionConfig.getConnection()) {
            new CardService(connection).blockCard(cardId, blockReason, boardColumn);
            System.out.printf("Card %d bloqueado com sucesso!\n", cardId);
        }catch(RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private void unblockCard() throws SQLException {
        var selectedId = getSelectedId();
        var boardColumn = board.getBoardColumns().stream()
                .filter(column -> column.getId().equals(selectedId))
                .findFirst().get();

               
        System.out.printf("Informe o ID do card da coluna %s que deseja desbloquear:\n", boardColumn.getId());
        var cardId = scanner.nextLong();
        if (boardColumn.getCards().stream().noneMatch(card -> card.getId().equals(cardId))) {
            System.out.printf("A coluna %s não possui o card %s.\n", boardColumn.getId(), cardId);
            return;
            
        }
        scanner.nextLine(); // Consume the newline character left by nextLong()
        System.out.println("Informe o motivo do desbloqueio:");
        var unblockReason = scanner.nextLine();
        try (var connection = ConnectionConfig.getConnection()) {
            new CardService(connection).unblockCard(cardId, unblockReason, boardColumn);
            System.out.printf("Card %d desbloqueado com sucesso!\n", cardId);
        }catch(RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private void cancelCard() throws SQLException {
        System.out.println("Informe o ID do card que deseja cancelar:");
        var cardId = scanner.nextLong();
        var cancelColumn = board.getCancelColumn();
        var boardColumnsInfo = board.getBoardColumns().stream()
                    .map(column -> new BoardColumnInfoDTO(
                        column.getId(),
                        column.getOrder(),
                        column.getKind()
                    )).toList(); 
        try (var connection = ConnectionConfig.getConnection()) {
            new CardService(connection).moveToCancelColumn(cardId, cancelColumn.getId(), boardColumnsInfo);
            System.out.printf("Card %d cancelado com sucesso!\n", cardId);

        }catch(RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private void showBoard() throws SQLException {
        try (var connection = ConnectionConfig.getConnection()) {
            var optional = new BoardQueryService(connection).showBoardDetails(board.getId());
            
            if (optional.isPresent()) {
                var boardDetails = optional.get();
                System.out.println("Detalhes do Board:");
                System.out.println("ID: " + boardDetails.id());
                System.out.println("Nome: " + boardDetails.name());
                System.out.println("Colunas:");
                boardDetails.columns().forEach(column -> {
                    System.out.printf("ID: %d, Tipo: %s, Cards: %d\n",
                            column.id(), column.kind(), column.cardsAmount());
                });
            } else {
                System.out.println("Board não encontrado.");
            }
        }
        
    }

    private void showColumn() throws SQLException {
        var selectedId = getSelectedId();
        try (var connection = ConnectionConfig.getConnection()) {
            var optional = new BoardColumnQueryService(connection).findById(selectedId);
            if (optional.isPresent()) {
                var column = optional.get();
                System.out.println("Detalhes da Coluna:");
                System.out.println("ID: " + column.getId());
                System.out.println("Nome: " + column.getName());
                System.out.println("Ordem: " + column.getOrder());
                System.out.println("Tipo: " + column.getKind().name());
                System.out.println("Cards:");
                column.getCards().forEach(card -> {
                    System.out.printf("Título: %s\n", card.getTitle());
                });
            } else {
                System.out.printf("Coluna %s não encontrada.\n", selectedId);
            }
        } 
    }




    private void showCard() throws SQLException {
        
        var selectedId = getSelectedId();
        var boardColumn = board.getBoardColumns().stream()
                .filter(column -> column.getId().equals(selectedId))
                .findFirst().get();
        System.out.println("Informe o ID do card da coluna " + boardColumn.getName() + " que deseja exibir:");

        
        var cardId = scanner.nextLong();
        if (boardColumn.getCards().stream().noneMatch(card -> card.getId().equals(cardId))) {
            System.out.printf("A coluna %s não possui o card %s.\n", boardColumn.getId(), cardId);
            return;
            
        }
        try (var connection = ConnectionConfig.getConnection()) {
            var optional = new CardQueryService(connection).findById(cardId);
            if (optional.isPresent()) {
                var card = optional.get();
                System.out.println("Detalhes do Card:");
                System.out.println("ID: " + card.id() + " - " + card.title());
                System.out.println("Descrição: " + card.description());
                System.out.println(card.blocked()? "Card está bloqueado. Motivo: " + card.blockReason() : "Card não está bloqueado.");
                System.out.println("Quantidade de bloqueios: " + card.blocksAmount());
                System.out.println("Coluna ID: " + card.columnId() + " - Nome: " + card.columnName());
                
            } else {
                System.out.printf("Card %s não encontrado.\n", cardId);
            }
        }
    }

    private long getSelectedId() {
        var columnsIds = board.getBoardColumns().stream()
                .map(column -> column.getId())
                .toList();
        var selectedId = -1L;
        
        while(!columnsIds.contains(selectedId)){
            System.out.printf("Selecione o Id da coluna do board %s:\n", board.getName());
            for (var column : board.getBoardColumns()) {
                System.out.printf("ID: %d - Nome: %s\n", column.getId(), column.getName());
            }
            selectedId = scanner.nextLong();
        }
        return selectedId;
    }
}
