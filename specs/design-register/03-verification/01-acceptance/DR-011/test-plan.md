# DR-011

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [登録検証](../../../02-internal-design/03-unit-scoped/verification/preview-check/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)

## 操作

バッチと画面の起点を切り替え、直接と間接を比較する。

## 期待結果

画面S → バッチJ → テーブルUを登録すると、Jの一覧でUは直接、Sの一覧でUは間接の依存先になる。

## 検証データ

`dependencies.json` の cases.DR-011 を使う。
