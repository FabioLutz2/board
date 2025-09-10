package com.github.FabioLutz.service;

import com.github.FabioLutz.dto.BoardColumnInfoDto;
import com.github.FabioLutz.dto.CardDetailsDto;
import com.github.FabioLutz.exception.CardBlockedException;
import com.github.FabioLutz.exception.CardFinishedException;
import com.github.FabioLutz.exception.EntityNotFoundException;
import com.github.FabioLutz.persistence.dao.BlockDao;
import com.github.FabioLutz.persistence.dao.CardDao;
import com.github.FabioLutz.persistence.entity.BoardColumnsKindEnum;
import com.github.FabioLutz.persistence.entity.CardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class CardService {
    private final Connection connection;

    public CardEntity create(final CardEntity card) throws SQLException {
        try {
            CardDao cardDao = new CardDao(connection);
            cardDao.insert(card);
            connection.commit();
            return card;
        } catch (SQLException sqlException) {
            connection.rollback();
            throw sqlException;
        }
    }

    public void moveToNextColumn(final Long cardId, final List<BoardColumnInfoDto> boardColumnInfoDtos)
    throws SQLException {
        try {
            CardDao cardDao = new CardDao(connection);
            Optional<CardDetailsDto> cardDetailsDtoOptional = cardDao.findById(cardId);

            CardDetailsDto cardDetailsDto = cardDetailsDtoOptional.orElseThrow(() -> new EntityNotFoundException(
                    "Card de id %s não foi encontrado".formatted(cardId)));

            if (cardDetailsDto.blocked()) {
                throw new CardBlockedException("Card %s bloqueado".formatted(cardId));
            }

            BoardColumnInfoDto currentColumn = boardColumnInfoDtos.stream().filter(bc -> bc.id()
                    .equals(cardDetailsDto.columnId())).findFirst().orElseThrow(() -> new IllegalStateException(
                    "Card pertence outro board"));

            if (currentColumn.kind().equals(BoardColumnsKindEnum.FINAL)) {
                throw new CardFinishedException("Card finalizado");
            }

            var nextColumn = boardColumnInfoDtos.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Card cancelado"));

            cardDao.moveToColumn(nextColumn.id(), cardId);
            connection.commit();
        } catch (SQLException sqlException) {
            connection.rollback();
            throw sqlException;
        }
    }

    public void cancel(final Long cardId, final Long cancelColumnId, final List<BoardColumnInfoDto> boardColumnInfoDtos)
    throws SQLException {
        try {
            CardDao cardDao = new CardDao(connection);
            Optional<CardDetailsDto> cardDetailsOptional = cardDao.findById(cardId);

            CardDetailsDto cardDetailsDto = cardDetailsOptional.orElseThrow(() -> new EntityNotFoundException(
                    "Card de id %s não foi encontrado".formatted(cardId)));

            if (cardDetailsDto.blocked()) {
                throw new CardBlockedException("Card %s bloqueado".formatted(cardId));
            }

            BoardColumnInfoDto currentColumn = boardColumnInfoDtos.stream().filter(bc -> bc.id()
                    .equals(cardDetailsDto.columnId())).findFirst().orElseThrow(() -> new IllegalStateException(
                    "Card pertence outro board"));

            if (currentColumn.kind().equals(BoardColumnsKindEnum.FINAL)) {
                throw new CardFinishedException("Card finalizado");
            }

            boardColumnInfoDtos.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Card cancelado"));

            cardDao.moveToColumn(cancelColumnId, cardId);
            connection.commit();
        } catch (SQLException sqlException) {
            connection.rollback();
            throw sqlException;
        }
    }

    public void block(final Long id, final String reason, final List<BoardColumnInfoDto> boardColumnInfoDtos)
    throws SQLException {
        try {
            CardDao cardDao = new CardDao(connection);
            Optional<CardDetailsDto> cardDetailsDtoOptional = cardDao.findById(id);

            CardDetailsDto cardDetailsDto = cardDetailsDtoOptional.orElseThrow(() -> new EntityNotFoundException(
                    "Card de id %s não foi encontrado".formatted(id)));

            if (cardDetailsDto.blocked()) {
                throw new CardBlockedException("Card %s bloqueado".formatted(id));
            }

            var currentColumn = boardColumnInfoDtos.stream()
                    .filter(bc -> bc.id().equals(cardDetailsDto.columnId()))
                    .findFirst()
                    .orElseThrow();
            if (currentColumn.kind().equals(BoardColumnsKindEnum.FINAL) || currentColumn.kind().equals(
                    BoardColumnsKindEnum.CANCEL)) {
                throw new IllegalStateException("Não é possível bloquear cards em %s".formatted(currentColumn.kind()));
            }
            BlockDao blockDao = new BlockDao(connection);
            blockDao.block(reason, id);
            connection.commit();
        } catch (SQLException sqlException) {
            connection.rollback();
            throw sqlException;
        }
    }

    public void unblock(final Long id, final String reason) throws SQLException {
        try {
            CardDao cardDao = new CardDao(connection);
            Optional<CardDetailsDto> cardDetailsDtoOptional = cardDao.findById(id);

            CardDetailsDto cardDetailsDto = cardDetailsDtoOptional.orElseThrow(() -> new EntityNotFoundException(
                    "Card de id %s não foi encontrado".formatted(id)));

            if (!cardDetailsDto.blocked()) {
                throw new CardBlockedException("Card %s não bloqueado".formatted(id));
            }

            BlockDao blockDao = new BlockDao(connection);
            blockDao.unblock(reason, id);

            connection.commit();
        } catch (SQLException sqlException) {
            connection.rollback();
            throw sqlException;
        }
    }
}
