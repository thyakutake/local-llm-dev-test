# 台帳の画面遷移

一覧を起点に所属と種類を選ぶ。登録・編集・削除の確定後は再取得し、取消時は元の一覧に戻る。

```mermaid
flowchart LR
    List[一覧] --> Form[登録・編集]
    Form -->|確定| List
    Form -->|不正な入力| Form
    List --> Confirm[削除確認]
    Confirm -->|取消・削除成功| List
    Confirm -->|参照中| Sources[参照元一覧]
    Sources --> List
    List --> Links[依存先登録・解除]
    Links --> Paths[経路と警告]
    Paths --> List
```

[項目と操作](../../02-internal-design/03-unit-scoped/registry/register/design.md) · [名称重複](../../03-verification/01-acceptance/DR-004/test-plan.md)
