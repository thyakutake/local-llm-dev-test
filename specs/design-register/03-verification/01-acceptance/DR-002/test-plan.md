# DR-002

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [所属管理](../../../02-internal-design/03-unit-scoped/registry/save-subdomain/design.md)
- [subdomains](../../../02-internal-design/03-unit-scoped/storage/subdomains/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [subdomain_documents](../../../02-internal-design/03-unit-scoped/storage/subdomain-documents/design.md)

## 操作

所属項目ありで削除を試す。全件移動後、取消と確定を分けてリンクを再取得する。

## 期待結果

所属項目が1件でも残るサブドメインは削除できない。最後の項目を移動した後、削除確認を取り消すと資料リンクは残り、確定するとサブドメインとリンクが一覧から消える。
