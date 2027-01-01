# DR-006

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [台帳取得](../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [項目保存](../../../02-internal-design/03-unit-scoped/registry/save-item/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [依存経路取得](../../../02-internal-design/03-unit-scoped/relations/get-dependencies/design.md)

## 操作

同種の2項目のIDを記録し、片方を改名して一覧と依存先を再取得する。

## 期待結果

同じ種類の項目を2件登録すると異なるIDが表示される。名称を変更しても、一覧と依存関係から同じIDを確認できる。
