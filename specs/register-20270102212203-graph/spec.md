# 設計書台帳 graph

package register に data class Edge(val source:Int,val target:Int,val mode:String?=null)、data class PathResult(val ids:List<Int>,val mode:String?,val cycle:Boolean)、fun trace(start:Int, edges:List<Edge>):List<PathResult> を実装する。各経路の途中も返す。起点単体は返さない。辺がなければ空リスト。1辺ごとに結果を1件追加し、modeは最後の辺の値そのもの。経路内で再訪した場合だけcycle=trueとしてその枝を終了する。例 1→2→3（read）では [1,2] null false と [1,2,3] read false を返す。別経路・合流・循環外の経路も残す。

## 対象と制約

実験フォルダ tests/2027-01-02-212203-llm-test。対象リポジトリ thyakutake/local-llm-dev-test。実験ID register-20270102212203。
変更可能なファイル
- tests/2027-01-02-212203-llm-test/backend/src/main/kotlin/register/Trace.kt

## 合格条件
- DR-010 画面S → API A → API B → テーブルTを登録すると、Sの一覧でTを間接の依存先として確認できる。
- DR-011 画面S → バッチJ → テーブルUを登録すると、Jの一覧でUは直接、Sの一覧でUは間接の依存先になる。
- DR-018 循環参照を登録でき、警告を表示する。循環が存在する場合でもシステムは無限ループしない。起点1に依存関係1→1だけを登録した場合、GET /api/dependencies/1 は ids=[1,1]、mode=null、cycle=true の1件だけを返す。最初の1辺で探索を終了し、[1,1,1] は返さない。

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
    "source": 6,
    "target": 8,
    "mode": "read"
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
  }
]
