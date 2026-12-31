CREATE TABLE agency_products (
    agency_id BIGINT NOT NULL REFERENCES agencies (id),
    product_id BIGINT NOT NULL REFERENCES bank_products (id),
    PRIMARY KEY (agency_id, product_id)
);

CREATE INDEX idx_agency_products_product ON agency_products (product_id);
