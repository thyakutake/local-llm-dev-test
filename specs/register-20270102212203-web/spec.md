# 設計書台帳 web

main.dart に main() と Widget registerApp(http.Client client, Future<bool> Function(Uri) open) を実装する。main は runApp で registerApp を起動し、実際のhttp.Clientとurl_launcherを渡す。registerApp は RegisterPage と documentLink を組み合わせる。項目の actions に資料リンクと依存関係一覧ボタンを設ける。選択したIDで GET /api/dependencies/{id} を呼び、ids、mode、cycle を持つ経路の配列を表示する。IDと名称を表示し、cycle=true の経路には循環参照と表示する。同じ応答にある通常経路も残す。空の配列と通信失敗を区別する。閉じる操作を設ける。直接依存の登録・解除は POST /api/register の edge と unlink を使う。既存ファイルの公開関数を再定義しない。 依存関係一覧と閉じるは日本語のTextボタン。通常経路に #2 伝票 の形式でIDと名称を表示する。

## 対象と制約

実験フォルダ tests/2027-01-02-212203-llm-test。対象リポジトリ thyakutake/local-llm-dev-test。実験ID register-20270102212203。
変更可能なファイル
- tests/2027-01-02-212203-llm-test/frontend/lib/main.dart

## 合格条件
- DR-017 画面、バッチ、API、テーブルはそれぞれ登録後に一覧で確認でき、対応する設計資料を開ける。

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

## 操作の検証

APIのID 1から、自己参照とテーブル2への参照を同時に返す
依存関係一覧を押して内容を確認し、閉じる
循環参照の警告とテーブル2への通常経路が共に表示され、閉じると一覧に戻る
固定テストは03-verification/04-web/paths_test.dart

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
