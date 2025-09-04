package com.jeffersonandrade.ui;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

 

import com.jeffersonandrade.persistence.config.ConnectionConfig;
import com.jeffersonandrade.persistence.entity.BoardColumnEntity;
import com.jeffersonandrade.persistence.entity.BoardColumnKindEnum;
import com.jeffersonandrade.persistence.entity.BoardEntity;
import com.jeffersonandrade.service.BoardQueryService;
import com.jeffersonandrade.service.BoardService;

public class MainMenu {

    private final Scanner scanner = new Scanner(System.in);

    public void execute() throws SQLException {
        System.out.println(" Bem-vindo ao gerenciador de boards, escolha uma opção:");
        var option = -1;
        while (true) {
            System.out.println("1 - Criar um novo board");
            System.out.println("2 - Selecionar um board existente");
            System.out.println("3 - Excluir um board");
            System.out.println("4 - Sair");
            option = scanner.nextInt();
            switch (option) {
                case 1 -> createBoard();
                case 2 -> selectBoard();
                case 3 -> deleteBoard();
                case 4 -> System.exit(0);
                default -> System.out.println("Opção inválida, tente novamente.");
            
        }

    }

}

    private void createBoard() throws SQLException {
        var entity = new BoardEntity();
        System.out.println("Digite o nome do board:");
        entity.setName(scanner.next());

        System.out.println("Seu board terá colunas além das 3 padrôes? Se sim, digite quantas, se não, digite 0:");
        var additionalColumns = scanner.nextInt();
        
        List<BoardColumnEntity> columns = new ArrayList<>();
        System.out.println("Digite o nome da coluna inicial do board");
        var initialColumnName = scanner.next();
        var initialColumn = createColumn(initialColumnName, 0, "initial");
        initialColumn.setBoard(entity);
        columns.add(initialColumn);
            

        for (int i = 0; i < additionalColumns; i++) {
            System.out.println("Digite o nome da coluna de tarefa pendente do board");
            var pendingColumnName = scanner.next();
            var pendingColumn = createColumn(pendingColumnName, i+1, "pending");
            pendingColumn.setBoard(entity);
            columns.add(pendingColumn);
        
        }
        System.out.println("Digite o nome da coluna final do board");
        var finalColumnName = scanner.next();
        var finalColumn = createColumn(finalColumnName, additionalColumns + 1, "final");
        finalColumn.setBoard(entity);
        columns.add(finalColumn);

        System.out.println("Digite o nome da coluna de cancelamento do board");
        var cancelColumnName = scanner.next();
        var cancelColumn = createColumn(cancelColumnName, additionalColumns + 2, "cancel");
        cancelColumn.setBoard(entity);
        columns.add(cancelColumn);
        entity.setBoardColumns(columns);
        
        try (var connection = ConnectionConfig.getConnection()) {
            var service = new BoardService(connection);
            var board = service.insert(entity);
            System.out.printf("O board %s foi criado com sucesso!\n", board.getName());
        } 
        
    }

    

    private void selectBoard() throws SQLException{
        System.out.println("Digite o ID do board que deseja selecionar:");
        var id = scanner.nextLong();
        try (var connection = ConnectionConfig.getConnection()) {
            var service = new BoardQueryService(connection);
            var optionalBoard = service.findById(id);
            optionalBoard.ifPresentOrElse(
                    b -> new BoardMenu(b).execute(),
                    () -> System.out.printf("O board com ID %s não foi encontrado.\n", id) );
            
        }
    }
        

    private void deleteBoard() throws SQLException{
        System.out.println("Digite o ID do board que deseja excluir:");
        var id = scanner.nextLong();
        try(var connection =ConnectionConfig.getConnection()){
            var service = new BoardService(connection);
            if(service.delete(id)){
                System.out.printf("O board %s foi excluído com sucesso!\n", id);
            } else {
                System.out.printf("O board %s não encontrado!\n", id);
            }
        }
    }

    private BoardColumnEntity createColumn(String columnName, int order, String kind) {
        var column = new BoardColumnEntity();
        column.setName(columnName);
        column.setOrder(order);
        column.setKind(BoardColumnKindEnum.findByName(kind));
        return column;
    }
}
    
