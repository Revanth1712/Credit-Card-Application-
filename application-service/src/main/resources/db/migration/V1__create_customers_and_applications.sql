CREATE TABLE customers (
    id                    BIGINT         NOT NULL AUTO_INCREMENT,
    full_name             VARCHAR(100)   NOT NULL,
    email                 VARCHAR(255)   NOT NULL,
    phone                 VARCHAR(16)    NOT NULL,
    employment_type       VARCHAR(20)    NOT NULL,
    annual_salary         DECIMAL(15, 2) NOT NULL,
    existing_credit_cards INT            NOT NULL,
    document_type         VARCHAR(30)    NOT NULL,
    document_number       VARCHAR(30)    NOT NULL,
    created_at            DATETIME(6)    NOT NULL,
    updated_at            DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_customers_email UNIQUE (email),
    CONSTRAINT uk_customers_document UNIQUE (document_type, document_number)
);

CREATE TABLE applications (
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    application_id VARCHAR(30)    NOT NULL,
    customer_id    BIGINT         NOT NULL,
    status         VARCHAR(30)    NOT NULL,
    credit_score   INT            NULL,
    card_type      VARCHAR(20)    NULL,
    credit_limit   DECIMAL(15, 2) NULL,
    submitted_at   DATETIME(6)    NOT NULL,
    updated_at     DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_applications_application_id UNIQUE (application_id),
    CONSTRAINT fk_applications_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
);