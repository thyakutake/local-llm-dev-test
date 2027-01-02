# 設計書台帳

[要件](brief.md) · [設計データ](traceability.json) · [合格条件](acceptance.json) · [検証用データ](dependencies.json)

## 資料一覧

- [要件定義](00-requirement/readme.md)
- [外部設計](01-external-design/readme.md)
- [内部設計](02-internal-design/readme.md)
- [検証](03-verification/readme.md)
- [運用](04-operation/readme.md)
- [配備](05-deployment/readme.md)

## サブドメイン

- [台帳管理](01-external-design/02-domain-scoped/registry/00-functional-map.md)
- [依存管理](01-external-design/02-domain-scoped/relations/00-functional-map.md)
- [検証](01-external-design/02-domain-scoped/verification/00-functional-map.md)
- [永続化](01-external-design/02-domain-scoped/storage/00-functional-map.md)

## 合格条件

- [DR-001](03-verification/01-acceptance/DR-001/test-plan.md) ログイン操作なしで台帳を開き、項目を登録・編集・削除できる。
- [DR-002](03-verification/01-acceptance/DR-002/test-plan.md) 所属項目が1件でも残るサブドメインは削除できない。最後の項目を移動した後、削除確認を取り消すと資料リンクは残り、確定するとサブドメインとリンクが一覧から消える。
- [DR-003](03-verification/01-acceptance/DR-003/test-plan.md) APIをサブドメインAからBへ移動すると、Aの一覧から消えてBの一覧に現れる。元のIDで同じ資料を開け、呼び出し元の画面から同じテーブルまで辿れる。
- [DR-004](03-verification/01-acceptance/DR-004/test-plan.md) サブドメインAに「検索API」がある場合、サブドメインBで同名のAPIを新規登録することも、既存APIをその名称に変更することもできない。
- [DR-005](03-verification/01-acceptance/DR-005/test-plan.md) 資料リンクを空欄のまま登録できる。再表示時に未登録と分かり、後からリンクを追加すると同じ項目から開ける。
- [DR-006](03-verification/01-acceptance/DR-006/test-plan.md) 同じ種類の項目を2件登録すると異なるIDが表示される。名称を変更しても、一覧と依存関係から同じIDを確認できる。
- [DR-007](03-verification/01-acceptance/DR-007/test-plan.md) APIとバッチの両方から参照されるテーブルは、片方の参照を解除しても削除できない。両方を解除すると削除できる。
- [DR-008](03-verification/01-acceptance/DR-008/test-plan.md) 画面SがAPI A経由でテーブルTを参照し、API B経由でTを更新する場合、Sの一覧で各経路と操作を区別できる。バッチが同じテーブルを直接参照・更新する場合は「両方」を表示する。
- [DR-009](03-verification/01-acceptance/DR-009/test-plan.md) 画面からテーブルを直接選べない。バッチからはテーブルを直接登録できる。
- [DR-010](03-verification/01-acceptance/DR-010/test-plan.md) 画面S → API A → API B → テーブルTを登録すると、Sの一覧でTを間接の依存先として確認できる。
- [DR-011](03-verification/01-acceptance/DR-011/test-plan.md) 画面S → バッチJ → テーブルUを登録すると、Jの一覧でUは直接、Sの一覧でUは間接の依存先になる。
- [DR-012](03-verification/01-acceptance/DR-012/test-plan.md) API Bの依存先をUIで変更すると、Bに到達する画面・バッチの一覧に反映される。登録元の直接の依存先は変わらない。
- [DR-013](03-verification/01-acceptance/DR-013/test-plan.md) 台帳共通の3種類の設計資料は各1件のリンクを登録でき、再表示時にも参照できる。
- [DR-014](03-verification/01-acceptance/DR-014/test-plan.md) サブドメインを2件登録し、それぞれに異なる資料リンクを設定できる。一覧で両方を確認できる。
- [DR-015](03-verification/01-acceptance/DR-015/test-plan.md) 画面・バッチ・API・テーブルはサブドメイン未選択または複数選択で登録できない。1つ選べば資料リンクがなくても登録できる。
- [DR-016](03-verification/01-acceptance/DR-016/test-plan.md) 別のサブドメインに所属する画面とAPIを関連づけても、双方の所属は変わらず、依存関係一覧で追跡できる。
- [DR-017](03-verification/01-acceptance/DR-017/test-plan.md) 画面、バッチ、API、テーブルはそれぞれ登録後に一覧で確認でき、対応する設計資料を開ける。
- [DR-018](03-verification/01-acceptance/DR-018/test-plan.md) 循環参照を登録でき、警告を表示する。循環が存在する場合でもシステムは無限ループしない。起点1に依存関係1→1だけを登録した場合、GET /api/dependencies/1 は ids=[1,1]、mode=null、cycle=true の1件だけを返す。最初の1辺で探索を終了し、[1,1,1] は返さない。
