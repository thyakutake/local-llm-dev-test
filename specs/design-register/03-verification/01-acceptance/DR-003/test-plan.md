# DR-003

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [項目保存](../../../02-internal-design/03-unit-scoped/registry/save-item/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [依存経路取得](../../../02-internal-design/03-unit-scoped/relations/get-dependencies/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)

## 操作

APIのIDとリンク、画面からの経路を記録してから所属を変更し、変更前後を比較する。

## 期待結果

APIをサブドメインAからBへ移動すると、Aの一覧から消えてBの一覧に現れる。元のIDで同じ資料を開け、呼び出し元の画面から同じテーブルまで辿れる。
