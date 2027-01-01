# DR-007

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [依存管理](../../../02-internal-design/03-unit-scoped/relations/save-edge/design.md)
- [項目削除](../../../02-internal-design/03-unit-scoped/registry/delete-item/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)

## 操作

APIとバッチの参照を1本ずつ解除し、各段階で削除を試みる。

## 期待結果

APIとバッチの両方から参照されるテーブルは、片方の参照を解除しても削除できない。両方を解除すると削除できる。
