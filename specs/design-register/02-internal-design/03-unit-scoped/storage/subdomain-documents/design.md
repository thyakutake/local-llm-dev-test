# subdomain_documents

[戻る](../../../../readme.md)

ID 10 / 永続化 / table

所属ごとの資料リンクを保持する。

## 入出力・制約

```json
{
  "columns": [
    "subdomain_id",
    "kind",
    "url"
  ],
  "primary": [
    "subdomain_id",
    "kind"
  ],
  "foreign": {
    "subdomain_id": "subdomains.id"
  }
}
```

## 直接の依存先

なし

## 関連する合格条件

- [DR-002](../../../../03-verification/01-acceptance/DR-002/test-plan.md)
- [DR-014](../../../../03-verification/01-acceptance/DR-014/test-plan.md)
