# DR-004

[戻る](../../../readme.md)

## 対象

- [設計書台帳](../../../02-internal-design/03-unit-scoped/registry/register/design.md)
- [台帳取得](../../../02-internal-design/03-unit-scoped/registry/get-register/design.md)
- [項目保存](../../../02-internal-design/03-unit-scoped/registry/save-item/design.md)
- [items](../../../02-internal-design/03-unit-scoped/storage/items/design.md)
- [subdomains](../../../02-internal-design/03-unit-scoped/storage/subdomains/design.md)
- [所属管理](../../../02-internal-design/03-unit-scoped/registry/save-subdomain/design.md)

## 操作

Aに検索API、Bに別名APIを作り、Bへの同名登録と名称変更を別々に試す。各拒否後に全件を再取得する。

## 期待結果

サブドメインAに「検索API」がある場合、サブドメインBで同名のAPIを新規登録することも、既存APIをその名称に変更することもできない。

## 入力例

```json
[
  {
    "action": "item",
    "kind": "api",
    "name": "検索API",
    "subdomain": "A",
    "status": 200
  },
  {
    "action": "item",
    "kind": "api",
    "name": "検索API",
    "subdomain": "B",
    "status": 409
  },
  {
    "action": "item",
    "id": "Bの既存APIのID",
    "name": "検索API",
    "subdomain": "B",
    "status": 409
  }
]
```
