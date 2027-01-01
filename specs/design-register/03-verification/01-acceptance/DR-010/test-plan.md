# DR-010

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [台帳取得](../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [依存経路取得](../../../02-internal-design/03-unit-scoped/relations/get-dependencies/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)

## 操作

画面から2つのAPIを経る経路を検証する。

## 期待結果

画面S → API A → API B → テーブルTを登録すると、Sの一覧でTを間接の依存先として確認できる。

## 検証データ

`dependencies.json` の cases.DR-010 を使う。
