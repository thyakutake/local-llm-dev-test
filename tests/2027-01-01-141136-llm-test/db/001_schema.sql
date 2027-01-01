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
    FOREIGN KEY (subdomain_id) REFERENCES subdomains(id),
    UNIQUE(kind, name)
);

CREATE TABLE dependencies (
    id SERIAL PRIMARY KEY,
    source_id INTEGER NOT NULL,
    target_id INTEGER NOT NULL,
    access_mode VARCHAR(10),
    UNIQUE(source_id, target_id),
    FOREIGN KEY (source_id) REFERENCES items(id) ON DELETE RESTRICT,
    FOREIGN KEY (target_id) REFERENCES items(id) ON DELETE RESTRICT
);

-- テーブルの制約を追加
ALTER TABLE items ADD CONSTRAINT chk_kind CHECK (kind IN ('screen', 'batch', 'api', 'table'));

-- アクセスモードの制約
ALTER TABLE dependencies ADD CONSTRAINT chk_access_mode CHECK (access_mode IN ('read', 'write', 'both'));

CREATE TABLE domain_documents (
    kind text PRIMARY KEY,
    url text NOT NULL
);
CREATE TABLE subdomain_documents (
    subdomain_id integer NOT NULL REFERENCES subdomains(id) ON DELETE CASCADE,
    kind text NOT NULL,
    url text NOT NULL,
    PRIMARY KEY (subdomain_id, kind)
);

-- +goose Down
DROP TABLE subdomain_documents;
DROP TABLE domain_documents;
DROP TABLE dependencies;
DROP TABLE items;
DROP TABLE subdomains;
