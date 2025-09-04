package com.jeffersonandrade.dto;

import com.jeffersonandrade.persistence.entity.BoardColumnKindEnum;

public record BoardColumnInfoDTO(Long id, int order, BoardColumnKindEnum kind) {

}
