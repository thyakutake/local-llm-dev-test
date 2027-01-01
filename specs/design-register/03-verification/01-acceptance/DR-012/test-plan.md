# DR-012

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [台帳取得](../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [登録検証](../../../02-internal-design/03-unit-scoped/verification/preview-check/design.md)
- [依存経路取得](../../../02-internal-design/03-unit-scoped/relations/get-dependencies/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [依存管理](../../../02-internal-design/03-unit-scoped/relations/save-edge/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)

## 操作

APIの末端操作を変更し、上流と直接の依存先を比較する。

## 期待結果

API Bの依存先をUIで変更すると、Bに到達する画面・バッチの一覧に反映される。登録元の直接の依存先は変わらない。

## 検証データ

`dependencies.json` の cases.DR-012 を使う。
