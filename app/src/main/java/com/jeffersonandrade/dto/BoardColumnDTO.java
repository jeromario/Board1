package com.jeffersonandrade.dto;

import com.jeffersonandrade.persistence.entity.BoardColumnKindEnum;

public record BoardColumnDTO(Long id, String name, int order, BoardColumnKindEnum kind, int cardsAmount) {

    

}
