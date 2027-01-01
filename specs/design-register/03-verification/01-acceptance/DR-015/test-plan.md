# DR-015

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [項目保存](../../../02-internal-design/03-unit-scoped/registry/save-item/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [subdomains](../../../02-internal-design/03-unit-scoped/storage/subdomains/design.md)

## 操作

4種類それぞれについて所属なし、複数、単一で登録を試す。

## 期待結果

画面・バッチ・API・テーブルはサブドメイン未選択または複数選択で登録できない。1つ選べば資料リンクがなくても登録できる。
