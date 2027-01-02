-- +goose Up
CREATE TABLE subdomains (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE items (
    id SERIAL PRIMARY KEY,
    kind VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    subdomain_id INTEGER NOT NULL,
    document_url TEXT,
    FOREIGN KEY (subdomain_id) REFERENCES subdomains(id) ON DELETE SET NULL,
    UNIQUE (kind, name),
    CHECK (kind IN ('type1', 'type2', 'type3', 'type4'))
);

CREATE TABLE dependencies (
    id SERIAL PRIMARY KEY,
    source_id INTEGER NOT NULL,
    target_id INTEGER NOT NULL,
    access_mode VARCHAR(10),
    FOREIGN KEY (source_id) REFERENCES items(id) ON DELETE SET NULL,
    FOREIGN KEY (target_id) REFERENCES items(id) ON DELETE SET NULL,
    UNIQUE (source_id, target_id),
    CHECK (access_mode IN ('read', 'write', 'both', NULL))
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
    FOREIGN KEY (subdomain_id) REFERENCES subdomains(id) ON DELETE SET NULL
);

-- +goose Down
DROP TABLE IF EXISTS subdomain_documents;
DROP TABLE IF EXISTS domain_documents;
DROP TABLE IF EXISTS dependencies;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS subdomains;