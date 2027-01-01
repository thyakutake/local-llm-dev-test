# DR-016

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [依存管理](../../../02-internal-design/03-unit-scoped/relations/save-edge/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [dependencies](../../../02-internal-design/03-unit-scoped/storage/dependencies/design.md)

## 操作

別所属の画面とAPIを関連付け、所属と経路を再取得する。

## 期待結果

別のサブドメインに所属する画面とAPIを関連づけても、双方の所属は変わらず、依存関係一覧で追跡できる。
