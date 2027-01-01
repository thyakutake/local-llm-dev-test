# DR-018

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [台帳取得](../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [依存経路取得](../../../02-internal-design/03-unit-scoped/relations/get-dependencies/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)
- [依存管理](../../../02-internal-design/03-unit-scoped/relations/save-edge/design.md)

## 操作

循環を保存し、警告、循環外への到達、再表示後の保持を検証する。

## 期待結果

循環参照を登録でき、警告を表示する。循環が存在する場合でもシステムは無限ループしない。

## 検証データ

`dependencies.json` の cases.DR-018 を使う。
