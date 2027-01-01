# DR-009

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [登録検証](../../../02-internal-design/03-unit-scoped/verification/preview-check/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [依存管理](../../../02-internal-design/03-unit-scoped/relations/save-edge/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)

## 操作

画面でテーブルが選択肢にないことと、バッチから登録可能なことを確認する。

## 期待結果

画面からテーブルを直接選べない。バッチからはテーブルを直接登録できる。

## 検証データ

`dependencies.json` の cases.DR-009 を使う。
