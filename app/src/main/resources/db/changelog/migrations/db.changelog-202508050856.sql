--liquibase formatted sql
--changeset jefferson:202508050856
--comment: boards table create
CREATE TABLE BOARDS (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
)ENGINE=InnoDB;
--rollback: DROP TABLE BOARDS
