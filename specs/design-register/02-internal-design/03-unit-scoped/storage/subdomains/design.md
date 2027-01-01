# subdomains

[戻る](../../../../readme.md)

ID 7 / 永続化 / table

サブドメインのIDと名称を保持する。

## 入出力・制約

```json
{
  "columns": [
    "id",
    "name"
  ],
  "primary": [
    "id"
  ],
  "unique": [
    "name"
  ]
}
```

## 直接の依存先

なし

## 関連する合格条件

- [DR-002](../../../../03-verification/01-acceptance/DR-002/test-plan.md)
- [DR-004](../../../../03-verification/01-acceptance/DR-004/test-plan.md)
- [DR-014](../../../../03-verification/01-acceptance/DR-014/test-plan.md)
- [DR-015](../../../../03-verification/01-acceptance/DR-015/test-plan.md)
