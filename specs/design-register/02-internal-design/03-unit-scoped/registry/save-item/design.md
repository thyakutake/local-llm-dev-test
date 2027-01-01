# 項目保存

[戻る](../../../../readme.md)

ID 3 / 台帳管理 / api

POST /api/register の item 操作で項目を登録・更新する。

## 入出力・制約

```json
{
  "action": "item",
  "create": [
    "kind",
    "name",
    "subdomain"
  ],
  "update": [
    "id",
    "name",
    "subdomain"
  ],
  "optional": [
    "url"
  ],
  "errors": {
    "400": "入力不正",
    "409": "名称重複または参照制約"
  },
  "method": "POST",
  "path": "/api/register",
  "response": "更新後の台帳状態"
}
```

## 直接の依存先

- [items](../../../../02-internal-design/03-unit-scoped/storage/items/design.md)（write）

## 関連する合格条件

- [DR-001](../../../../03-verification/01-acceptance/DR-001/test-plan.md)
- [DR-003](../../../../03-verification/01-acceptance/DR-003/test-plan.md)
- [DR-004](../../../../03-verification/01-acceptance/DR-004/test-plan.md)
- [DR-005](../../../../03-verification/01-acceptance/DR-005/test-plan.md)
- [DR-006](../../../../03-verification/01-acceptance/DR-006/test-plan.md)
- [DR-008](../../../../03-verification/01-acceptance/DR-008/test-plan.md)
- [DR-015](../../../../03-verification/01-acceptance/DR-015/test-plan.md)
- [DR-017](../../../../03-verification/01-acceptance/DR-017/test-plan.md)
