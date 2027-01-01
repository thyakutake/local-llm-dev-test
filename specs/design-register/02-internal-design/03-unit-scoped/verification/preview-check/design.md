# 登録検証

[戻る](../../../../readme.md)

ID 5 / 検証 / batch

空の検証環境で登録・変更・削除を検証する。

## 入出力・制約

```json
{
  "entry": "verify_preview.py",
  "precondition": "専用の空DB",
  "postcondition": "作成した検証データを削除する"
}
```

## 直接の依存先

- [台帳取得](../../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [項目保存](../../../../02-internal-design/03-unit-scoped/registry/save-item/design.md)
- [所属管理](../../../../02-internal-design/03-unit-scoped/registry/save-subdomain/design.md)
- [資料管理](../../../../02-internal-design/03-unit-scoped/registry/save-document/design.md)
- [項目削除](../../../../02-internal-design/03-unit-scoped/registry/delete-item/design.md)

## 関連する合格条件

- [DR-008](../../../../03-verification/01-acceptance/DR-008/test-plan.md)
- [DR-009](../../../../03-verification/01-acceptance/DR-009/test-plan.md)
- [DR-011](../../../../03-verification/01-acceptance/DR-011/test-plan.md)
- [DR-012](../../../../03-verification/01-acceptance/DR-012/test-plan.md)
