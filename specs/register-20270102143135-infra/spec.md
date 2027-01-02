# 設計書台帳 infra

Helmでregister-apiとregister-webのDeploymentとServiceを各1つ用意する。8080番、imagePullPolicy Never、各々のreadinessProbeを設定。値はapiImage、webImage、databaseHostを使用。APIのDB_PASSWORDはregister-db Secretのpassword。Argo CD Applicationは指定されたリポジトリの実験フォルダ内helmを参照する。実験用namespaceとApplication名は実験ID。targetRevisionは配備側が確定SHAに置換する。

## 対象と制約

実験フォルダ tests/2027-01-02-143135-llm-test。対象リポジトリ thyakutake/local-llm-dev-test。実験ID register-20270102143135。
変更可能なファイル
- tests/2027-01-02-143135-llm-test/helm/templates/app.yaml
- tests/2027-01-02-143135-llm-test/deployment/application.yaml

## 合格条件
- INF-002 kind上でHelmを使い、Argo CDが対象コミットを同期してAPIとWebの両方がReadyになる。
- INF-003 ローカルのWeb入口から画面、WebAssembly、APIに接続でき、実験専用DBを使用する。

## 関係する設計

[]

## 配備契約

Argo CDはargocd namespace、projectはdefault、destinationはhttps://kubernetes.default.svc。source.repoURLはhttps://github.com/thyakutake/local-llm-dev-test.git、source.pathはtests/2027-01-02-143135-llm-test/helm。同期はautomated。任意の追加リソースや権限は付与しない。
