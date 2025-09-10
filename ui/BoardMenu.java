package com.github.FabioLutz.ui;

import com.github.FabioLutz.dto.BoardColumnInfoDto;
import com.github.FabioLutz.persistence.config.ConnectionConfig;
import com.github.FabioLutz.persistence.entity.BoardColumnsEntity;
import com.github.FabioLutz.persistence.entity.BoardEntity;
import com.github.FabioLutz.persistence.entity.CardEntity;
import com.github.FabioLutz.service.BoardColumnsQueryService;
import com.github.FabioLutz.service.BoardQueryService;
import com.github.FabioLutz.service.CardQueryService;
import com.github.FabioLutz.service.CardService;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

@AllArgsConstructor
public class BoardMenu {
    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    private final BoardEntity board;

    public void execute() {
        try {
            System.out.println("Selecione a operação para " + board.getId());

            int option;
            do {
                System.out.println("""
                                   1 - Criar card
                                   2 - Mover card
                                   3 - Bloquear card
                                   4 - Desbloquear card
                                   5 - Cancelar card
                                   6 - Ver board
                                   7 - Ver coluna
                                   8 - Ver card
                                   0 - Voltar
                                   """);
                option = scanner.nextInt();

                switch (option) {
                    case 1 -> createCard();
                    case 2 -> moveCard();
                    case 3 -> blockCard();
                    case 4 -> unblockCard();
                    case 5 -> cancelCard();
                    case 6 -> showBoard();
                    case 7 -> showColumn();
                    case 8 -> showCard();
                    default -> System.out.println("Opção inválida");
                }
            } while (option != 0);
        } catch (SQLException e) {
            e.printStackTrace();
            System.exit(0);
        }
    }

    private void createCard() throws SQLException {
        CardEntity card = new CardEntity();

        System.out.println("Informe o título:");
        card.setTitle(scanner.next());

        System.out.println("Informe a descrição:");
        card.setDescription(scanner.next());

        card.setBoardColumns(board.getInitialColumn());

        try (Connection connection = ConnectionConfig.getConnection()) {
            new CardService(connection).create(card);
        }
    }

    private void moveCard() throws SQLException {
        System.out.println("Informe id do card:");
        Long cardId = scanner.nextLong();

        var boardColumnsInfo = board.getBoardColumns().stream().map(bc -> new BoardColumnInfoDto(
                bc.getId(),
                bc.getOrder(),
                bc.getKind()
        )).toList();
        try (Connection connection = ConnectionConfig.getConnection()) {
            new CardService(connection).moveToNextColumn(cardId, boardColumnsInfo);
        } catch (RuntimeException runtimeException) {
            System.out.println(runtimeException.getMessage());
        }
    }

    private void blockCard() throws SQLException {
        System.out.println("Informe o id do card:");
        Long cardId = scanner.nextLong();

        System.out.println("Informe o motivo:");
        String reason = scanner.next();

        var boardColumnsInfo = board.getBoardColumns().stream().map(bc -> new BoardColumnInfoDto(
                bc.getId(),
                bc.getOrder(),
                bc.getKind()
        )).toList();

        try (Connection connection = ConnectionConfig.getConnection()) {
            new CardService(connection).block(cardId, reason, boardColumnsInfo);
        } catch (RuntimeException | SQLException runtimeException) {
            System.out.println(runtimeException.getMessage());
        }
    }

    private void unblockCard() {
        System.out.println("Informe o id do card:");
        Long cardId = scanner.nextLong();

        System.out.println("Informe o motivo:");
        String reason = scanner.next();

        try (Connection connection = ConnectionConfig.getConnection()) {
            new CardService(connection).unblock(cardId, reason);
        } catch (RuntimeException | SQLException runtimeException) {
            System.out.println(runtimeException.getMessage());
        }
    }

    private void cancelCard() {
        System.out.println("Informe o id do card:");
        Long cardId = scanner.nextLong();

        BoardColumnsEntity cancelColumn = board.getCancelColumn();

        var boardColumnsInfo = board.getBoardColumns().stream().map(bc -> new BoardColumnInfoDto(
                bc.getId(),
                bc.getOrder(),
                bc.getKind()
        )).toList();

        try (Connection connection = ConnectionConfig.getConnection()) {
            new CardService(connection).cancel(cardId, cancelColumn.getId(), boardColumnsInfo);
        } catch (RuntimeException | SQLException runtimeException) {
            System.out.println(runtimeException.getMessage());
        }
    }

    private void showBoard() throws SQLException {
        try (Connection connection = ConnectionConfig.getConnection()) {
            var boardDetailsDtoOptional = new BoardQueryService(connection).showBoardDetails(board.getId());

            boardDetailsDtoOptional.ifPresent(b -> {
                System.out.printf("Board [%s,%s]\n", b.id(), b.name());
                b.boardColumnsDtos().forEach(c -> System.out.printf(
                        "Coluna [%s] tipo [%s] tem %s cards\n",
                        c.name(),
                        c.kind(),
                        c.cardsAmount()
                ));
            });
        }
    }

    private void showColumn() throws SQLException {
        var columnsIds = board.getBoardColumns().stream().map(BoardColumnsEntity::getId).toList();

        Long selectedColumn = -1L;
        while (!columnsIds.contains(selectedColumn)) {
            System.out.printf("Escolha a coluna do board %s\n", board.getName());

            board.getBoardColumns().forEach(boardColumnEntity1 -> System.out.printf(
                    "%s - %s [%s]\n",
                    boardColumnEntity1.getId(),
                    boardColumnEntity1.getName(),
                    boardColumnEntity1.getKind()
            ));

            selectedColumn = scanner.nextLong();
        }

        try (Connection connection = ConnectionConfig.getConnection()) {
            Optional<BoardColumnsEntity> boardColumnEntity = new BoardColumnsQueryService(connection).findById(
                    selectedColumn);

            boardColumnEntity.ifPresent(boardColumnEntity2 -> {
                System.out.printf("Coluna %s tipo %s\n", boardColumnEntity2.getName(), boardColumnEntity2.getKind());
                boardColumnEntity2.getCards().forEach(cardEntity -> System.out.printf(
                        "Card %s - %s\nDescrição: %s\n",
                        cardEntity.getId(),
                        cardEntity.getTitle(),
                        cardEntity.getDescription()
                ));
            });
        }
    }

    private void showCard() throws SQLException {
        System.out.println("Informe id do card:");
        Long selectedCardId = scanner.nextLong();

        try (Connection connection = ConnectionConfig.getConnection()) {
            new CardQueryService(connection).findById(selectedCardId).ifPresentOrElse(
                    c -> {
                        System.out.printf("Card %s - %s.\nDescrição: %s\n ", c.id(), c.title(), c.description());
                        System.out.println(c.blocked() ? "Bloqueado por: " + c.blockReason() : "Não bloqueado");
                        System.out.printf("Já bloqueado %s vezes\n", c.blockAmount());
                        System.out.printf("Está na coluna: %s - %s\n", c.columnId(), c.columnName());
                    }, () -> System.out.println("Não existe id " + selectedCardId)
            );
        }
    }
}
