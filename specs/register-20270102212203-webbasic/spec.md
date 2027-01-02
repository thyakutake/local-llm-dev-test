# 設計書台帳 webbasic

register_page.dart に RegisterPage を実装する。コンストラクタ RegisterPage({required http.Client client, required Widget Function(Map<String,dynamic> item) actions})。GET /api/register で初期状態を読む。POST /api/register は JSON 本文に action を含める。成功時は返った台帳全体で状態を更新する。URI は Uri.base.resolve で組み立てる。サブドメインを作成・選択し、種類を選び、名称と所属で登録・編集・削除確認を行う。項目の行に #ID 名称、編集、削除、actions(item) を表示する。設計資料URL（任意）は登録・編集で url として送信する。登録済みの項目は document_url を持つ。後続の操作は actions に委ね、他の実装ファイルは参照しない。 画面内の操作ラベルは日本語のTextを使う。所属は「#3 A」の形式のチェックボックス、種類も「画面」「バッチ」「API」「テーブル」のチェックボックスとする。登録、編集、保存、削除、取消、サブドメインのボタンを置く。名称はフォーム先頭のTextField。削除はAlertDialogの削除で確定。登録はkind=screen/batch/api/table、name、subdomain=所属ID、urlを送る。編集はidとname、subdomain、urlを送り、削除はaction=deleteItemとidを送る。

## 対象と制約

実験フォルダ tests/2027-01-02-212203-llm-test。対象リポジトリ thyakutake/local-llm-dev-test。実験ID register-20270102212203。
変更可能なファイル
- tests/2027-01-02-212203-llm-test/frontend/lib/register_page.dart

## 合格条件
- DR-001 ログイン操作なしで台帳を開き、項目を登録・編集・削除できる。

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
    "source": 14,
    "target": 4,
    "mode": "write"
  }
]

## 操作の検証

所属A、空の項目一覧、種類は画面、名前は作成
登録、名称を変更に編集、削除を確認
POSTのitem操作で同じIDの名称が更新され、deleteItem後に一覧から消える
固定テストは03-verification/04-web/basic_test.dart

## APIの入力と応答

GET /api/register の応答は subdomains（id、name）と items（id、kind、name、subdomain_id、document_url）を含む。POSTはactionを含むJSONを送り、同じ形の応答を受け取る。
