-- +goose Up
-- SQL in this section is executed when the migration is applied.
CREATE TABLE subdomains (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE items (
    id SERIAL PRIMARY KEY,
    kind VARCHAR(255) NOT NULL CHECK (kind IN ('screen', 'batch', 'api', 'table')),
    name VARCHAR(255) NOT NULL,
    subdomain_id INTEGER NOT NULL REFERENCES subdomains(id) ON DELETE RESTRICT,
    document_url VARCHAR(255),
    UNIQUE(kind, name)
);

CREATE TABLE dependencies (
    id SERIAL PRIMARY KEY,
    source_id INTEGER NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    target_id INTEGER NOT NULL REFERENCES items(id) ON DELETE RESTRICT,
    access_mode VARCHAR(255) CHECK (access_mode IN ('read', 'write', 'both') OR access_mode IS NULL),
    UNIQUE(source_id, target_id)
);

CREATE TABLE domain_documents (
    kind VARCHAR(255) PRIMARY KEY,
    url VARCHAR(255) NOT NULL
);

CREATE TABLE subdomain_documents (
    subdomain_id INTEGER NOT NULL REFERENCES subdomains(id) ON DELETE CASCADE,
    kind VARCHAR(255) NOT NULL,
    url VARCHAR(255) NOT NULL,
    PRIMARY KEY (subdomain_id, kind)
);

-- +goose Down
-- SQL in this section is executed when the migration is rolled back.
DROP TABLE IF EXISTS subdomain_documents;
DROP TABLE IF EXISTS domain_documents;
DROP TABLE IF EXISTS dependencies;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS subdomains;