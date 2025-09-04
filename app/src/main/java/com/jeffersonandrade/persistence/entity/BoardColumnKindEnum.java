package com.jeffersonandrade.persistence.entity;

public enum BoardColumnKindEnum {
    INITIAL,
    FINAL,
    CANCEL,
    PENDING;

    public static BoardColumnKindEnum findByName(String kind) {
        return switch (kind.toUpperCase()) {
            case "INITIAL" -> INITIAL;
            case "FINAL" -> FINAL;
            case "CANCEL" -> CANCEL;
            case "PENDING" -> PENDING;
            default -> throw new IllegalArgumentException("Unknown kind: " + kind);
        };
    }
    

}
