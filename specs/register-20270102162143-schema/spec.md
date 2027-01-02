# 設計書台帳 schema

GooseのUpとDownを実装する。指示行は厳密に -- +goose Up と -- +goose Down。作成順はsubdomains、items、dependencies、domain_documents、subdomain_documents。削除は逆順。5テーブルの列、主キー、外部キー、一意制約を守る。IDは自動採番。参照中の削除は拒否し、所属削除時は所属資料のみ連動削除する。items.kindはscreen、batch、api、tableの4文字列だけを許可する。dependencies.access_modeはread/write/bothまたはNULLに制限する。itemsとdependenciesの外部キーはON DELETE RESTRICT、subdomain_documentsだけON DELETE CASCADE。

## 対象と制約

実験フォルダ tests/2027-01-02-162143-llm-test。対象リポジトリ thyakutake/local-llm-dev-test。実験ID register-20270102162143。
変更可能なファイル
- tests/2027-01-02-162143-llm-test/db/001_schema.sql

## 合格条件
- INF-001 専用のAlloyDB OmniでGooseのUp・Down・Upが成功し、5テーブルと制約を確認できる。

## 関係する設計

[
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
  }
]

## 設計上の直接依存

source と target は設計項目のID。設計上の関係を示す。利用者が登録するデータや検証用の経路を実装に埋め込まない。
[]
