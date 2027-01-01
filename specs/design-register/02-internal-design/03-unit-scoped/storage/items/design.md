# items

[戻る](../../../../readme.md)

ID 4 / 永続化 / table

項目のID、種類、名称、所属、資料リンクを保持する。

## 入出力・制約

```json
{
  "columns": [
    "id",
    "kind",
    "name",
    "subdomain_id",
    "document_url"
  ],
  "primary": [
    "id"
  ],
  "unique": [
    "kind",
    "name"
  ],
  "required": [
    "kind",
    "name",
    "subdomain_id"
  ],
  "foreign": {
    "subdomain_id": "subdomains.id"
  }
}
```

## 直接の依存先

なし

## 関連する合格条件

- [DR-001](../../../../03-verification/01-acceptance/DR-001/test-plan.md)
- [DR-002](../../../../03-verification/01-acceptance/DR-002/test-plan.md)
- [DR-003](../../../../03-verification/01-acceptance/DR-003/test-plan.md)
- [DR-004](../../../../03-verification/01-acceptance/DR-004/test-plan.md)
- [DR-005](../../../../03-verification/01-acceptance/DR-005/test-plan.md)
- [DR-006](../../../../03-verification/01-acceptance/DR-006/test-plan.md)
- [DR-007](../../../../03-verification/01-acceptance/DR-007/test-plan.md)
- [DR-008](../../../../03-verification/01-acceptance/DR-008/test-plan.md)
- [DR-009](../../../../03-verification/01-acceptance/DR-009/test-plan.md)
- [DR-010](../../../../03-verification/01-acceptance/DR-010/test-plan.md)
- [DR-011](../../../../03-verification/01-acceptance/DR-011/test-plan.md)
- [DR-012](../../../../03-verification/01-acceptance/DR-012/test-plan.md)
- [DR-015](../../../../03-verification/01-acceptance/DR-015/test-plan.md)
- [DR-016](../../../../03-verification/01-acceptance/DR-016/test-plan.md)
- [DR-017](../../../../03-verification/01-acceptance/DR-017/test-plan.md)
- [DR-018](../../../../03-verification/01-acceptance/DR-018/test-plan.md)
