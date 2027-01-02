-- +goose Up
-- SQL in this section is executed when the migration is applied.
CREATE TABLE subdomains (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE items (
    id SERIAL PRIMARY KEY,
    kind VARCHAR(10) CHECK (kind IN ('screen', 'batch', 'api', 'table')) NOT NULL,
    name VARCHAR(255) NOT NULL,
    subdomain_id INTEGER NOT NULL,
    document_url TEXT,
    FOREIGN KEY (subdomain_id) REFERENCES subdomains(id) ON DELETE RESTRICT,
    UNIQUE (kind, name)
);

CREATE TABLE dependencies (
    id SERIAL PRIMARY KEY,
    source_id INTEGER NOT NULL,
    target_id INTEGER NOT NULL,
    access_mode VARCHAR(10) CHECK (access_mode IN ('read', 'write', 'both') OR access_mode IS NULL),
    FOREIGN KEY (source_id) REFERENCES items(id) ON DELETE RESTRICT,
    FOREIGN KEY (target_id) REFERENCES items(id) ON DELETE RESTRICT,
    UNIQUE (source_id, target_id)
);

CREATE TABLE domain_documents (
    kind VARCHAR(50) PRIMARY KEY,
    url TEXT NOT NULL
);

CREATE TABLE subdomain_documents (
    subdomain_id INTEGER NOT NULL,
    kind VARCHAR(50) NOT NULL,
    url TEXT NOT NULL,
    PRIMARY KEY (subdomain_id, kind),
    FOREIGN KEY (subdomain_id) REFERENCES subdomains(id) ON DELETE CASCADE
);

-- +goose Down
-- SQL in this section is executed when the migration is rolled back.
DROP TABLE IF EXISTS subdomain_documents;
DROP TABLE IF EXISTS domain_documents;
DROP TABLE IF EXISTS dependencies;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS subdomains;