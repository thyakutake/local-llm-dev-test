# dependencies

[戻る](../../../../readme.md)

ID 8 / 永続化 / table

直接の依存先とテーブル操作区分を保持する。

## 入出力・制約

```json
{
  "columns": [
    "id",
    "source_id",
    "target_id",
    "access_mode"
  ],
  "primary": [
    "id"
  ],
  "unique": [
    "source_id",
    "target_id"
  ],
  "foreign": {
    "source_id": "items.id",
    "target_id": "items.id"
  }
}
```

## 直接の依存先

なし

## 関連する合格条件

- [DR-003](../../../../03-verification/01-acceptance/DR-003/test-plan.md)
- [DR-007](../../../../03-verification/01-acceptance/DR-007/test-plan.md)
- [DR-008](../../../../03-verification/01-acceptance/DR-008/test-plan.md)
- [DR-009](../../../../03-verification/01-acceptance/DR-009/test-plan.md)
- [DR-010](../../../../03-verification/01-acceptance/DR-010/test-plan.md)
- [DR-011](../../../../03-verification/01-acceptance/DR-011/test-plan.md)
- [DR-012](../../../../03-verification/01-acceptance/DR-012/test-plan.md)
- [DR-016](../../../../03-verification/01-acceptance/DR-016/test-plan.md)
- [DR-018](../../../../03-verification/01-acceptance/DR-018/test-plan.md)
