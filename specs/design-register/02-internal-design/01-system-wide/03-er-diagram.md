# 台帳のデータモデル

```mermaid
erDiagram
    subdomains ||--o{ items : belongs
    subdomains ||--o{ subdomain_documents : owns
    items ||--o{ dependencies : source
    items ||--o{ dependencies : target
    domain_documents {
        text kind PK
        text url
    }
```

項目は必ず1所属。名称は種類ごとにドメイン全体で一意。参照中の項目は削除を拒否する。各資料の種類と所有者の組は一意。列と制約は[永続化](../../01-external-design/02-domain-scoped/storage/00-functional-map.md)を参照する。
