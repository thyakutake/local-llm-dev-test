# 台帳取得

[戻る](../../../../readme.md)

ID 2 / 台帳管理 / api

GET /api/register で台帳の状態を返す。

## 入出力・制約

```json
{
  "method": "GET",
  "path": "/api/register",
  "response": [
    "subdomains",
    "items",
    "edges",
    "documents",
    "subdocuments",
    "domainKinds",
    "subdomainKinds"
  ]
}
```

## 直接の依存先

- [items](../../../../02-internal-design/03-unit-scoped/storage/items/design.md)（read）
- [subdomains](../../../../02-internal-design/03-unit-scoped/storage/subdomains/design.md)（read）
- [dependencies](../../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)（read）
- [domain_documents](../../../../02-internal-design/03-unit-scoped/storage/domain-documents/design.md)（read）
- [subdomain_documents](../../../../02-internal-design/03-unit-scoped/storage/subdomain-documents/design.md)（read）

## 関連する合格条件

- [DR-001](../../../../03-verification/01-acceptance/DR-001/test-plan.md)
- [DR-004](../../../../03-verification/01-acceptance/DR-004/test-plan.md)
- [DR-005](../../../../03-verification/01-acceptance/DR-005/test-plan.md)
- [DR-006](../../../../03-verification/01-acceptance/DR-006/test-plan.md)
- [DR-008](../../../../03-verification/01-acceptance/DR-008/test-plan.md)
- [DR-010](../../../../03-verification/01-acceptance/DR-010/test-plan.md)
- [DR-012](../../../../03-verification/01-acceptance/DR-012/test-plan.md)
- [DR-017](../../../../03-verification/01-acceptance/DR-017/test-plan.md)
- [DR-018](../../../../03-verification/01-acceptance/DR-018/test-plan.md)
