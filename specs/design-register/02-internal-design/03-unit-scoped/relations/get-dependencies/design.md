# 依存経路取得

[戻る](../../../../readme.md)

ID 6 / 依存管理 / api

GET /api/dependencies/{id} で起点からの経路と循環を返す。

## 入出力・制約

```json
{
  "method": "GET",
  "path": "/api/dependencies/{id}",
  "required": [
    "id"
  ],
  "response": [
    "ids",
    "mode",
    "cycle"
  ],
  "self_reference": {
    "rule": "起点自身への依存は最初の1辺で循環と判定し、その経路の探索を終了する。",
    "start": 1,
    "edges": [
      {
        "source": 1,
        "target": 1,
        "mode": null
      }
    ],
    "result": [
      {
        "ids": [
          1,
          1
        ],
        "mode": null,
        "cycle": true
      }
    ]
  }
}
```

## 直接の依存先

- [dependencies](../../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)（read）

## 関連する合格条件

- [DR-003](../../../../03-verification/01-acceptance/DR-003/test-plan.md)
- [DR-006](../../../../03-verification/01-acceptance/DR-006/test-plan.md)
- [DR-008](../../../../03-verification/01-acceptance/DR-008/test-plan.md)
- [DR-010](../../../../03-verification/01-acceptance/DR-010/test-plan.md)
- [DR-012](../../../../03-verification/01-acceptance/DR-012/test-plan.md)
- [DR-018](../../../../03-verification/01-acceptance/DR-018/test-plan.md)
