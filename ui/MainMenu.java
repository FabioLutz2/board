package com.github.FabioLutz.ui;

import com.github.FabioLutz.persistence.config.ConnectionConfig;
import com.github.FabioLutz.persistence.entity.BoardColumnsEntity;
import com.github.FabioLutz.persistence.entity.BoardColumnsKindEnum;
import com.github.FabioLutz.persistence.entity.BoardEntity;
import com.github.FabioLutz.service.BoardQueryService;
import com.github.FabioLutz.service.BoardService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MainMenu {
    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    public void execute() throws SQLException {
        int option;
        while (true) {
            System.out.println("""
                               1 - Criar novo board
                               2 - Selecionar board
                               3 - Excluir board
                               0 - Sair
                               """);
            option = scanner.nextInt();

            switch (option) {
                case 0 -> System.exit(0);
                case 1 -> createBoard();
                case 2 -> selectBoard();
                case 3 -> deleteBoard();
                default -> System.out.println("Opção inválida");
            }
        }
    }

    private void createBoard() throws SQLException {
        BoardEntity boardEntity = new BoardEntity();
        System.out.println("Insira o nome do board:");
        boardEntity.setName(scanner.next());

        System.out.println("Informe a quantidade de colunas adicionais (padrão 3):");
        int additionalColumns = scanner.nextInt();

        List<BoardColumnsEntity> boardColumnEntities = new ArrayList<>();

        System.out.println("Nome da coluna inicial:");
        String initialColumnName = scanner.next();
        BoardColumnsEntity initialColumn = createColumn(initialColumnName, BoardColumnsKindEnum.INITIAL, 0);
        boardColumnEntities.add(initialColumn);

        for (int i = 0; i < additionalColumns; i++) {
            System.out.println("Nome da coluna de tarefa pendente:");
            String pendingColumnName = scanner.next();
            BoardColumnsEntity pendingColumn = createColumn(pendingColumnName, BoardColumnsKindEnum.PENDING, i + 1);
            boardColumnEntities.add(pendingColumn);
        }

        System.out.println("Nome da coluna final:");
        String finalColumnName = scanner.next();
        BoardColumnsEntity finalColumn = createColumn(
                finalColumnName,
                BoardColumnsKindEnum.FINAL,
                additionalColumns + 1
        );
        boardColumnEntities.add(finalColumn);

        System.out.println("Nome da coluna de cancelamento:");
        String cancelColumnName = scanner.next();
        BoardColumnsEntity cancelColumn = createColumn(
                cancelColumnName,
                BoardColumnsKindEnum.CANCEL,
                additionalColumns + 2
        );
        boardColumnEntities.add(cancelColumn);

        boardEntity.setBoardColumns(boardColumnEntities);
        try (Connection connection = ConnectionConfig.getConnection()) {
            BoardService boardService = new BoardService(connection);
            boardService.insert(boardEntity);
        }
    }

    private void selectBoard() throws SQLException {
        System.out.println("Insira o id do board:");
        Long id = scanner.nextLong();
        try (Connection connection = ConnectionConfig.getConnection()) {
            BoardQueryService boardQueryService = new BoardQueryService(connection);
            Optional<BoardEntity> optionalBoardEntity = boardQueryService.findById(id);

            optionalBoardEntity.ifPresentOrElse(
                    b -> new BoardMenu(b).execute(),
                    () -> System.out.println(id + " não foi encontrado")
            );
        }
    }

    private void deleteBoard() throws SQLException {
        System.out.println("Insira o id do board:");
        Long id = scanner.nextLong();
        try (Connection connection = ConnectionConfig.getConnection()) {
            BoardService boardService = new BoardService(connection);
            if (boardService.delete(id)) {
                System.out.println(id + " foi deletado");
            } else {
                System.out.println(id + " não encontrado");
            }
        }
    }

    private BoardColumnsEntity createColumn(final String name, final BoardColumnsKindEnum kind, final int order) {
        BoardColumnsEntity boardColumn = new BoardColumnsEntity();
        boardColumn.setName(name);
        boardColumn.setKind(kind);
        boardColumn.setOrder(order);
        return boardColumn;
    }
}
