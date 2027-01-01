# 資料管理

[戻る](../../../../readme.md)

ID 12 / 台帳管理 / api

POST /api/register の document 操作で資料リンクを更新する。

## 入出力・制約

```json
{
  "action": "document",
  "required": [
    "kind"
  ],
  "optional": [
    "subdomain",
    "url"
  ],
  "method": "POST",
  "path": "/api/register",
  "response": "更新後の台帳状態"
}
```

## 直接の依存先

- [domain_documents](../../../../02-internal-design/03-unit-scoped/storage/domain-documents/design.md)（write）
- [subdomain_documents](../../../../02-internal-design/03-unit-scoped/storage/subdomain-documents/design.md)（write）

## 関連する合格条件

- [DR-013](../../../../03-verification/01-acceptance/DR-013/test-plan.md)
- [DR-014](../../../../03-verification/01-acceptance/DR-014/test-plan.md)
