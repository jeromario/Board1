package com.jeffersonandrade.persistence.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
public class BoardEntity {

    private Long id;
    private String name;
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<BoardColumnEntity> boardColumns = new ArrayList<>();

    public BoardColumnEntity getInitialColumn() {
        return getFilteredColumn(column -> column.getKind() == BoardColumnKindEnum.INITIAL);
    }

    public BoardColumnEntity getCancelColumn() {
        return getFilteredColumn(column -> column.getKind() == BoardColumnKindEnum.CANCEL);
    }

    private BoardColumnEntity getFilteredColumn(Predicate<BoardColumnEntity> predicate) {
        return boardColumns.stream()
                .filter(predicate)
                .findFirst()
                .orElseThrow();
    }

    

}
