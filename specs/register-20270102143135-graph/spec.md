# 設計書台帳 graph

package register に data class Edge(val source:Int,val target:Int,val mode:String?=null)、data class PathResult(val ids:List<Int>,val mode:String?,val cycle:Boolean)、fun trace(start:Int, edges:List<Edge>):List<PathResult> を実装する。各経路の途中も返す。起点単体は返さない。辺がなければ空リスト。1辺ごとに結果を1件追加し、modeは最後の辺の値そのもの。経路内で再訪した場合だけcycle=trueとしてその枝を終了する。例 1→2→3（read）では [1,2] null false と [1,2,3] read false を返す。別経路・合流・循環外の経路も残す。

## 対象と制約

実験フォルダ tests/2027-01-02-143135-llm-test。対象リポジトリ thyakutake/local-llm-dev-test。実験ID register-20270102143135。
変更可能なファイル
- tests/2027-01-02-143135-llm-test/backend/src/main/kotlin/register/Trace.kt

## 合格条件
- DR-010 画面S → API A → API B → テーブルTを登録すると、Sの一覧でTを間接の依存先として確認できる。
- DR-011 画面S → バッチJ → テーブルUを登録すると、Jの一覧でUは直接、Sの一覧でUは間接の依存先になる。
- DR-018 循環参照を登録でき、警告を表示する。循環が存在する場合でもシステムは無限ループしない。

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
  }
]
