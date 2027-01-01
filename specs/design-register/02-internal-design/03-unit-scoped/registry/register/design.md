# 設計書台帳

[戻る](../../../../readme.md)

ID 1 / 台帳管理 / screen

画面から一覧、登録、変更、削除、依存先を操作する。

## 入出力・制約

```json
{
  "events": [
    "一覧の初期表示",
    "所属選択",
    "新規登録",
    "編集・移動",
    "削除確認",
    "依存先の登録・解除",
    "経路表示"
  ],
  "fields": [
    "ID（自動採番・読取専用）",
    "種類",
    "名称",
    "所属（単一選択）",
    "資料URL（任意）"
  ],
  "errors": [
    "名称重複",
    "所属未選択",
    "参照中の削除",
    "循環警告（保存可能）"
  ]
}
```

## 直接の依存先

- [台帳取得](../../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [項目保存](../../../../02-internal-design/03-unit-scoped/registry/save-item/design.md)
- [依存経路取得](../../../../02-internal-design/03-unit-scoped/relations/get-dependencies/design.md)
- [所属管理](../../../../02-internal-design/03-unit-scoped/registry/save-subdomain/design.md)
- [資料管理](../../../../02-internal-design/03-unit-scoped/registry/save-document/design.md)
- [依存管理](../../../../02-internal-design/03-unit-scoped/relations/save-edge/design.md)
- [項目削除](../../../../02-internal-design/03-unit-scoped/registry/delete-item/design.md)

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
- [DR-013](../../../../03-verification/01-acceptance/DR-013/test-plan.md)
- [DR-014](../../../../03-verification/01-acceptance/DR-014/test-plan.md)
- [DR-015](../../../../03-verification/01-acceptance/DR-015/test-plan.md)
- [DR-016](../../../../03-verification/01-acceptance/DR-016/test-plan.md)
- [DR-017](../../../../03-verification/01-acceptance/DR-017/test-plan.md)
- [DR-018](../../../../03-verification/01-acceptance/DR-018/test-plan.md)
