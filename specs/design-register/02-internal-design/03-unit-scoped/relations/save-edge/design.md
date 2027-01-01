# 依存管理

[戻る](../../../../readme.md)

ID 13 / 依存管理 / api

POST /api/register の edge・unlink 操作で直接の依存関係を更新する。

## 入出力・制約

```json
{
  "actions": {
    "edge": [
      "source",
      "target",
      "mode（テーブル宛のみ）"
    ],
    "unlink": [
      "source",
      "target"
    ]
  },
  "method": "POST",
  "path": "/api/register",
  "response": "更新後の台帳状態"
}
```

## 直接の依存先

- [items](../../../../02-internal-design/03-unit-scoped/storage/items/design.md)（read）
- [dependencies](../../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)（write）

## 関連する合格条件

- [DR-007](../../../../03-verification/01-acceptance/DR-007/test-plan.md)
- [DR-008](../../../../03-verification/01-acceptance/DR-008/test-plan.md)
- [DR-009](../../../../03-verification/01-acceptance/DR-009/test-plan.md)
- [DR-012](../../../../03-verification/01-acceptance/DR-012/test-plan.md)
- [DR-016](../../../../03-verification/01-acceptance/DR-016/test-plan.md)
- [DR-018](../../../../03-verification/01-acceptance/DR-018/test-plan.md)
