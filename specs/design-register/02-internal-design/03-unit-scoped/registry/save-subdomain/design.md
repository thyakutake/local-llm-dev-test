# 所属管理

[戻る](../../../../readme.md)

ID 11 / 台帳管理 / api

POST /api/register の subdomain・deleteSubdomain 操作を扱う。

## 入出力・制約

```json
{
  "actions": {
    "subdomain": [
      "name",
      "id（変更時）"
    ],
    "deleteSubdomain": [
      "id"
    ]
  },
  "method": "POST",
  "path": "/api/register",
  "response": "更新後の台帳状態"
}
```

## 直接の依存先

- [subdomains](../../../../02-internal-design/03-unit-scoped/storage/subdomains/design.md)（write）
- [subdomain_documents](../../../../02-internal-design/03-unit-scoped/storage/subdomain-documents/design.md)（write）

## 関連する合格条件

- [DR-002](../../../../03-verification/01-acceptance/DR-002/test-plan.md)
- [DR-004](../../../../03-verification/01-acceptance/DR-004/test-plan.md)
- [DR-014](../../../../03-verification/01-acceptance/DR-014/test-plan.md)
