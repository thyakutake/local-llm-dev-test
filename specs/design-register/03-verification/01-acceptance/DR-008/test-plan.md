# DR-008

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [台帳取得](../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [項目保存](../../../02-internal-design/03-unit-scoped/registry/save-item/design.md)
- [登録検証](../../../02-internal-design/03-unit-scoped/verification/preview-check/design.md)
- [依存経路取得](../../../02-internal-design/03-unit-scoped/relations/get-dependencies/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [依存管理](../../../02-internal-design/03-unit-scoped/relations/save-edge/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)

## 操作

同じテーブルへの参照・更新・両方を経路別に比較する。

## 期待結果

画面SがAPI A経由でテーブルTを参照し、API B経由でTを更新する場合、Sの一覧で各経路と操作を区別できる。バッチが同じテーブルを直接参照・更新する場合は「両方」を表示する。

## 検証データ

`dependencies.json` の cases.DR-008 を使う。
