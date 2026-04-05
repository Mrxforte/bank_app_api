CREATE TABLE cards (
    id BIGSERIAL PRIMARY KEY,
    card_number VARCHAR(255) NOT NULL,
    card_number_hash VARCHAR(64) NOT NULL UNIQUE,
    balance NUMERIC(19,2) NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    owner_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_cards_users FOREIGN KEY (owner_id) REFERENCES users(id)
);

CREATE TABLE transfers (
    id BIGSERIAL PRIMARY KEY,
    source_card_id BIGINT NOT NULL,
    target_card_id BIGINT NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_transfers_source FOREIGN KEY (source_card_id) REFERENCES cards(id),
    CONSTRAINT fk_transfers_target FOREIGN KEY (target_card_id) REFERENCES cards(id)
);
