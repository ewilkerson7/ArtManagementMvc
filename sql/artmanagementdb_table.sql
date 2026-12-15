use artmanagementdb;

DROP TABLE `artmanagementdb`.`transaction_arts`;
DROP TABLE `artmanagementdb`.`transaction`;
DROP TABLE `artmanagementdb`.`art`;

-- Create the Art table based on Art.java and its subclasses
-- Uses SINGLE_TABLE inheritance with an art_type discriminator column[cite: 6]
CREATE TABLE art
(
    id                INT         NOT NULL AUTO_INCREMENT,
    art_id            VARCHAR(10) NOT NULL,
    art_type          VARCHAR(31) NOT NULL,
    price DOUBLE,
    year_created      INT,
    title             VARCHAR(255),
    description       VARCHAR(500),
    author_name       VARCHAR(255),
    available         BOOLEAN,
    style             VARCHAR(255),
    technique         VARCHAR(255),
    category          VARCHAR(255),
    height_inches DOUBLE,
    width_inches DOUBLE,
    open_edition_type VARCHAR(255),
    material          VARCHAR(255),
    weight_ounces DOUBLE,
    PRIMARY KEY (id)
);

-- Create the Transaction table based on Transaction.java and Customer.java
-- Customer fields are embedded directly into this table[cite: 7, 12]
CREATE TABLE `transaction`
(
    id               INT          NOT NULL AUTO_INCREMENT,
    transaction_id   VARCHAR(255) NOT NULL,
    first_name       VARCHAR(255),
    last_name        VARCHAR(255),
    mailing_address  VARCHAR(255),
    phone_number     VARCHAR(255),
    email            VARCHAR(255),
    transaction_date DATE,
    transaction_price DOUBLE,
    PRIMARY KEY (id)
);

-- Create the Many-to-Many join table for Transaction and Art[cite: 12]
CREATE TABLE `transaction_arts`
(
    id             INT NOT NULL AUTO_INCREMENT,
    transaction_id INT NOT NULL,
    art_id         INT NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (transaction_id) REFERENCES `transaction` (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    FOREIGN KEY (art_id) REFERENCES art (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);