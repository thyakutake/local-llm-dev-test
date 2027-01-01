# 項目削除

[戻る](../../../../readme.md)

ID 14 / 台帳管理 / api

POST /api/register の deleteItem 操作で項目を削除する。

## 入出力・制約

```json
{
  "action": "deleteItem",
  "required": [
    "id"
  ],
  "method": "POST",
  "path": "/api/register",
  "response": "更新後の台帳状態"
}
```

## 直接の依存先

- [items](../../../../02-internal-design/03-unit-scoped/storage/items/design.md)（write）

## 関連する合格条件

- [DR-001](../../../../03-verification/01-acceptance/DR-001/test-plan.md)
- [DR-007](../../../../03-verification/01-acceptance/DR-007/test-plan.md)
