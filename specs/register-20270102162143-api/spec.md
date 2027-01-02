# 設計書台帳 api

package register の main で8080番のHTTP APIを起動する。JDBC_URL、DB_USER、DB_PASSWORDを使う。GET /api/register と POST /api/register はJSONの全状態を返す。操作はactionで識別する。項目の所属はsubdomain、資料URLはurlで受け取る。更新時も元のIDと種類を保持。空のURLはNULL。edgesはsource,target,mode、itemsはid,kind,name,subdomain_id,document_url。GET /api/dependencies/{id} は trace の結果を返す。入力不正400、名称重複・参照制約409。資料の種類はbriefの共通3種類と所属9種類を使う。

## 対象と制約

実験フォルダ tests/2027-01-02-162143-llm-test。対象リポジトリ thyakutake/local-llm-dev-test。実験ID register-20270102162143。
変更可能なファイル
- tests/2027-01-02-162143-llm-test/backend/src/main/kotlin/register/Server.kt

## 合格条件
- DR-002 所属項目が1件でも残るサブドメインは削除できない。最後の項目を移動した後、削除確認を取り消すと資料リンクは残り、確定するとサブドメインとリンクが一覧から消える。
- DR-003 APIをサブドメインAからBへ移動すると、Aの一覧から消えてBの一覧に現れる。元のIDで同じ資料を開け、呼び出し元の画面から同じテーブルまで辿れる。
- DR-004 サブドメインAに「検索API」がある場合、サブドメインBで同名のAPIを新規登録することも、既存APIをその名称に変更することもできない。
- DR-006 同じ種類の項目を2件登録すると異なるIDが表示される。名称を変更しても、一覧と依存関係から同じIDを確認できる。
- DR-007 APIとバッチの両方から参照されるテーブルは、片方の参照を解除しても削除できない。両方を解除すると削除できる。
- DR-008 画面SがAPI A経由でテーブルTを参照し、API B経由でTを更新する場合、Sの一覧で各経路と操作を区別できる。バッチが同じテーブルを直接参照・更新する場合は「両方」を表示する。
- DR-009 画面からテーブルを直接選べない。バッチからはテーブルを直接登録できる。
- DR-012 API Bの依存先をUIで変更すると、Bに到達する画面・バッチの一覧に反映される。登録元の直接の依存先は変わらない。
- DR-013 台帳共通の3種類の設計資料は各1件のリンクを登録でき、再表示時にも参照できる。
- DR-014 サブドメインを2件登録し、それぞれに異なる資料リンクを設定できる。一覧で両方を確認できる。
- DR-015 画面・バッチ・API・テーブルはサブドメイン未選択または複数選択で登録できない。1つ選べば資料リンクがなくても登録できる。
- DR-016 別のサブドメインに所属する画面とAPIを関連づけても、双方の所属は変わらず、依存関係一覧で追跡できる。

## 関係する設計

[
  {
    "id": 1,
    "name": "設計書台帳",
    "contract": {
      "events": [
        "一覧の初期表示",
        "所属選択",
        "新規登録",
        "編集・移動",
        "削除確認",
        "依存先の登録・解除",
        "経路表示"
      ],
      "fields": [
        "ID（自動採番・読取専用）",
        "種類",
        "名称",
        "所属（単一選択）",
        "資料URL（任意）"
      ],
      "errors": [
        "名称重複",
        "所属未選択",
        "参照中の削除",
        "循環警告（保存可能）"
      ]
    }
  },
  {
    "id": 2,
    "name": "台帳取得",
    "contract": {
      "method": "GET",
      "path": "/api/register",
      "response": [
        "subdomains",
        "items",
        "edges",
        "documents",
        "subdocuments",
        "domainKinds",
        "subdomainKinds"
      ]
    }
  },
  {
    "id": 3,
    "name": "項目保存",
    "contract": {
      "action": "item",
      "create": [
        "kind",
        "name",
        "subdomain"
      ],
      "update": [
        "id",
        "name",
        "subdomain"
      ],
      "optional": [
        "url"
      ],
      "errors": {
        "400": "入力不正",
        "409": "名称重複または参照制約"
      },
      "method": "POST",
      "path": "/api/register",
      "response": "更新後の台帳状態"
    }
  },
  {
    "id": 4,
    "name": "items",
    "contract": {
      "columns": [
        "id",
        "kind",
        "name",
        "subdomain_id",
        "document_url"
      ],
      "primary": [
        "id"
      ],
      "unique": [
        "kind",
        "name"
      ],
      "required": [
        "kind",
        "name",
        "subdomain_id"
      ],
      "foreign": {
        "subdomain_id": "subdomains.id"
      }
    }
  },
  {
    "id": 5,
    "name": "登録検証",
    "contract": {
      "entry": "verify_preview.py",
      "precondition": "専用の空DB",
      "postcondition": "作成した検証データを削除する"
    }
  },
  {
    "id": 6,
    "name": "依存経路取得",
    "contract": {
      "method": "GET",
      "path": "/api/dependencies/{id}",
      "required": [
        "id"
      ],
      "response": [
        "ids",
        "mode",
        "cycle"
      ],
      "self_reference": {
        "rule": "起点自身への依存は最初の1辺で循環と判定し、その経路の探索を終了する。",
        "start": 1,
        "edges": [
          {
            "source": 1,
            "target": 1,
            "mode": null
          }
        ],
        "result": [
          {
            "ids": [
              1,
              1
            ],
            "mode": null,
            "cycle": true
          }
        ]
      }
    }
  },
  {
    "id": 7,
    "name": "subdomains",
    "contract": {
      "columns": [
        "id",
        "name"
      ],
      "primary": [
        "id"
      ],
      "unique": [
        "name"
      ]
    }
  },
  {
    "id": 8,
    "name": "dependencies",
    "contract": {
      "columns": [
        "id",
        "source_id",
        "target_id",
        "access_mode"
      ],
      "primary": [
        "id"
      ],
      "unique": [
        "source_id",
        "target_id"
      ],
      "foreign": {
        "source_id": "items.id",
        "target_id": "items.id"
      }
    }
  },
  {
    "id": 9,
    "name": "domain_documents",
    "contract": {
      "columns": [
        "kind",
        "url"
      ],
      "primary": [
        "kind"
      ]
    }
  },
  {
    "id": 10,
    "name": "subdomain_documents",
    "contract": {
      "columns": [
        "subdomain_id",
        "kind",
        "url"
      ],
      "primary": [
        "subdomain_id",
        "kind"
      ],
      "foreign": {
        "subdomain_id": "subdomains.id"
      }
    }
  },
  {
    "id": 11,
    "name": "所属管理",
    "contract": {
      "actions": {
        "subdomain": [
          "name",
          "id（変更時）"
        ],
        "deleteSubdomain": [
          "id"
        ]
      },
      "method": "POST",
      "path": "/api/register",
      "response": "更新後の台帳状態"
    }
  },
  {
    "id": 12,
    "name": "資料管理",
    "contract": {
      "action": "document",
      "required": [
        "kind"
      ],
      "optional": [
        "subdomain",
        "url"
      ],
      "method": "POST",
      "path": "/api/register",
      "response": "更新後の台帳状態"
    }
  },
  {
    "id": 13,
    "name": "依存管理",
    "contract": {
      "actions": {
        "edge": [
          "source",
          "target",
          "mode（テーブル宛のみ）"
        ],
        "unlink": [
          "source",
          "target"
        ]
      },
      "method": "POST",
      "path": "/api/register",
      "response": "更新後の台帳状態"
    }
  },
  {
    "id": 14,
    "name": "項目削除",
    "contract": {
      "action": "deleteItem",
      "required": [
        "id"
      ],
      "method": "POST",
      "path": "/api/register",
      "response": "更新後の台帳状態"
    }
  }
]

## 設計上の直接依存

source と target は設計項目のID。設計上の関係を示す。利用者が登録するデータや検証用の経路を実装に埋め込まない。
[
  {
    "source": 1,
    "target": 2
  },
  {
    "source": 1,
    "target": 3
  },
  {
    "source": 1,
    "target": 6
  },
  {
    "source": 1,
    "target": 11
  },
  {
    "source": 1,
    "target": 12
  },
  {
    "source": 1,
    "target": 13
  },
  {
    "source": 1,
    "target": 14
  },
  {
    "source": 5,
    "target": 2
  },
  {
    "source": 5,
    "target": 3
  },
  {
    "source": 5,
    "target": 11
  },
  {
    "source": 5,
    "target": 12
  },
  {
    "source": 5,
    "target": 14
  },
  {
    "source": 2,
    "target": 4,
    "mode": "read"
  },
  {
    "source": 2,
    "target": 7,
    "mode": "read"
  },
  {
    "source": 2,
    "target": 8,
    "mode": "read"
  },
  {
    "source": 2,
    "target": 9,
    "mode": "read"
  },
  {
    "source": 2,
    "target": 10,
    "mode": "read"
  },
  {
    "source": 3,
    "target": 4,
    "mode": "write"
  },
  {
    "source": 6,
    "target": 8,
    "mode": "read"
  },
  {
    "source": 11,
    "target": 7,
    "mode": "write"
  },
  {
    "source": 11,
    "target": 10,
    "mode": "write"
  },
  {
    "source": 12,
    "target": 9,
    "mode": "write"
  },
  {
    "source": 12,
    "target": 10,
    "mode": "write"
  },
  {
    "source": 13,
    "target": 4,
    "mode": "read"
  },
  {
    "source": 13,
    "target": 8,
    "mode": "write"
  },
  {
    "source": 14,
    "target": 4,
    "mode": "write"
  }
]

## 共通の仕様

# 継続利用するテストプロジェクト｜設計書台帳

環境構築のワークロードで繰り返し使う開発課題。原本は `local-llm-playground` に置く。実行時は必要な定義を対象リポジトリに展開し、そこで確定した仕様と合格条件を使う。

## 作るもの

一つのドメインの設計資料と、画面・バッチ・API・テーブルの情報を管理するWebアプリ。サブドメインは画面・バッチ・API・テーブルの所属を定める名前空間とする。各項目は登録済みのサブドメインを必ず1つ選んで登録する。共有する項目には対応する名前空間を定義し、他の名前空間からの利用は依存関係として記録する。

- 台帳全体でプロジェクト憲章、サブドメイン構成図、サブドメイン構成の記述書へのリンクを各1件登録する。
- サブドメインを登録し、一覧で確認する。サブドメインごとに概要記述書、業務フロー（AS-IS・TO-BE）、要件定義書、基本設計書、画面遷移図、画面一覧、データフロー、バッチ一覧へのリンクを登録する。
- 画面、バッチ、API、テーブルをそれぞれ登録し、設計資料へのリンクと一覧を提供する。
- APIと依存関係を一覧で確認する。

設計資料のリンクは任意とする。サブドメインは名称だけで登録できる。画面・バッチ・API・テーブルは名称と所属サブドメインを必須とする。未登録の資料は一覧で確認でき、後からリンクを追加できる。

## 利用者と権限

このMacで架空データを使う。ログインは不要とし、利用者は全員、台帳の閲覧・登録・編集・削除を行える。アプリへのアクセスはローカルに限定する。

## 外部設計の参考資料

添付のトレーサビリティ表は、一覧の列構成や関連の表現、ER図を検討するための補強資料として使う。機能範囲は上記の叩き台から定める。

## この課題に指定された技術・配置条件

- データベースはローカルで稼働するAlloyDB Omniを使用する。実験ごとにデータを分離し、利用したコンテナイメージの版を記録する。
- バックエンドはKotlin、フロントエンドはDart・Flutter Web。ブラウザ側はWebAssemblyを指定する。
- kindを使うKubernetes環境で、ノードとPodの構成は実装側に委ねる。
- Argo CDとHelmによるクラスタへの反映、Gooseによるデータベースの変更を自動化する。Helmの構成は対象リポジトリの定義に従い、各実行フォルダ内に置く。
- 作業先の `main` への反映をポーリングし、対象の実行フォルダをデプロイする。Helmの設定と反映手順は対象リポジトリの定義に従う。

## 所属の変更

画面・バッチ・API・テーブルは登録済みの別のサブドメインへ移動できる。移動後も所属は一つとし、ID、設計資料へのリンク、参照元と依存先の関係を維持する。

## サブドメインの削除

所属する画面・バッチ・API・テーブルが残っている間は削除を拒否する。すべての項目を移動または削除した後、利用者に確認してサブドメインとその資料リンクを削除する。リンク先の資料は保持する。

## 名称の一意性

名称は項目の種類ごとにドメイン全体で一意とする。登録時と名称変更時に、所属サブドメインをまたいで同じ種類の項目との重複を拒否する。

## IDの採番と表示

台帳は画面、バッチ、API、テーブルの登録時に一意のIDを自動採番する。各一覧、詳細、依存関係一覧に名称とIDを表示する。名称変更後もIDと登録済みの依存関係を維持する。

## 依存関係の登録と参照

利用者がUIで直接の依存先を登録する。画面とバッチは外部設計、APIは詳細設計の情報を持つ。

| 登録元 | 登録できる直接の依存先 |
| --- | --- |
| 画面 | バッチ、API |
| バッチ | バッチ、API、テーブル |
| API | API、テーブル |

API・バッチからテーブルへの直接の依存関係には、UIで「参照」「更新」「両方」のいずれかを登録する。画面やバッチの一覧では、テーブルに至る経路ごとに操作を確認できる。画面からテーブルへの直接登録は不可。依存関係一覧では、登録済みの関係を辿って間接の依存先を計算し、直接の依存先と区別して表示する。計算結果から依存関係を自動登録・更新しない。

画面やバッチから複数のAPIを経由する場合も、途中のAPIと到達するテーブルを一覧に含める。画面からバッチを経由する場合も同様に辿る。

### 依存先の削除

依存先として登録されているAPI・バッチ・テーブルを削除しようとした場合、直接の参照元を一覧で表示する。利用者がすべての参照を解除するまで削除を拒否する。依存関係の自動解除は行わない。

### 循環参照の警告

実際の依存関係を記録できるよう、API同士・バッチ同士の循環を含む登録を許可する。依存関係一覧では循環する経路を警告として示す。警告は登録や保存を妨げず、登録済みの関係を変更しない。

**循環参照が存在する場合でも、システムは無限ループしてはならない。**
