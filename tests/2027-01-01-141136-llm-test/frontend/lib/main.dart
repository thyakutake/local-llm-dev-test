import 'dart:convert';
import 'package:material_ui/material_ui.dart';
import 'package:http/http.dart' as http;
import 'package:url_launcher/url_launcher.dart';

void main() => runApp(
    const MaterialApp(home: Register(), debugShowCheckedModeBanner: false));

const kinds = {'screen': '画面', 'batch': 'バッチ', 'api': 'API', 'table': 'テーブル'};
const modes = {'read': '参照', 'write': '更新', 'both': '両方'};
const allowed = {
  'screen': ['api', 'batch'],
  'batch': ['api', 'batch', 'table'],
  'api': ['api', 'table']
};

class Register extends StatefulWidget {
  const Register({super.key});
  @override
  State<Register> createState() => _RegisterState();
}

class _RegisterState extends State<Register> {
  Map data = {};
  int? sub;
  String kind = 'screen';
  bool busy = false;
  List get items => data['items'] ?? [];
  List get groups => data['subdomains'] ?? [];
  List get edges => data['edges'] ?? [];
  Map item(int id) => items.firstWhere((x) => x['id'] == id);
  String label(Map x) => '#${x['id']} ${x['name']}';
  Uri endpoint(String path) => Uri.base.resolve('/api/$path');

  @override
  void initState() {
    super.initState();
    refresh();
  }

  Future<void> refresh([Map? change]) async {
    if (busy) return;
    setState(() => busy = true);
    try {
      final response = change == null
          ? await http.get(endpoint('register'))
          : await http.post(endpoint('register'),
              headers: {'Content-Type': 'application/json'},
              body: jsonEncode(change));
      final result = jsonDecode(utf8.decode(response.bodyBytes));
      if (response.statusCode != 200) throw result['error'];
      if (mounted)
        setState(() {
          data = result;
          if (!groups.any((x) => x['id'] == sub)) sub = null;
        });
    } catch (e) {
      error(e);
    } finally {
      if (mounted) setState(() => busy = false);
    }
  }

  void error(Object e) {
    if (mounted)
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
  }

  Future<void> edit(
      {Map? original,
      bool group = false,
      String? document,
      String? url}) async {
    final name = TextEditingController(text: original?['name']);
    final link = TextEditingController(text: url ?? original?['document_url']);
    int? selected = original?['subdomain_id'] ?? sub;
    final save = await showDialog<bool>(
        context: context,
        builder: (ctx) => StatefulBuilder(
            builder: (ctx, update) => AlertDialog(
                  title: Text(document ?? (group ? 'サブドメイン' : kinds[kind]!)),
                  content: SizedBox(
                      width: 430,
                      child: Column(mainAxisSize: MainAxisSize.min, children: [
                        if (document == null)
                          TextField(
                              controller: name,
                              decoration:
                                  const InputDecoration(labelText: '名称')),
                        if (!group && document == null)
                          DropdownButtonFormField<int>(
                              initialValue: selected,
                              decoration:
                                  const InputDecoration(labelText: '所属サブドメイン'),
                              items: [
                                for (final x in groups)
                                  DropdownMenuItem(
                                      value: x['id'] as int,
                                      child: Text(x['name']))
                              ],
                              onChanged: (v) => update(() => selected = v)),
                        if (!group)
                          TextField(
                              controller: link,
                              decoration: const InputDecoration(
                                  labelText: '設計資料URL（任意）')),
                      ])),
                  actions: [
                    TextButton(
                        onPressed: () => Navigator.pop(ctx),
                        child: const Text('取消')),
                    FilledButton(
                        onPressed: () => Navigator.pop(ctx, true),
                        child: const Text('保存'))
                  ],
                )));
    if (save == true) {
      await refresh({
        'action': document != null
            ? 'document'
            : group
                ? 'subdomain'
                : 'item',
        'id': original?['id'],
        'name': name.text,
        'kind': document ?? kind,
        'subdomain': selected,
        'url': link.text
      });
    }
    name.dispose();
    link.dispose();
  }

  Future<void> remove(Map x, bool group) async {
    final refs = group
        ? items.where((i) => i['subdomain_id'] == x['id']).toList()
        : edges
            .where((e) => e['target'] == x['id'])
            .map((e) => item(e['source']))
            .toList();
    if (refs.isNotEmpty) {
      await showDialog<void>(
          context: context,
          builder: (ctx) =>
              AlertDialog(
                  title: const Text('削除できません'),
                  content:
                      Text('先に所属・参照を解除してください。\n${refs.map((ref) => label(ref as Map)).join('\n')}'),
                  actions: [
                    TextButton(
                        onPressed: () => Navigator.pop(ctx),
                        child: const Text('閉じる'))
                  ]));
      return;
    }
    if (edges.any((e) => e['source'] == x['id']) && !group) {
      error('先に依存関係を解除してください');
      return;
    }
    final confirm = await showDialog<bool>(
        context: context,
        builder: (ctx) => AlertDialog(
                title: Text('${label(x)} を削除しますか？'),
                content: const Text('台帳の資料リンクも削除します。'),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(ctx),
                      child: const Text('取消')),
                  FilledButton(
                      onPressed: () => Navigator.pop(ctx, true),
                      child: const Text('削除'))
                ]));
    if (confirm == true)
      await refresh(
          {'action': group ? 'deleteSubdomain' : 'deleteItem', 'id': x['id']});
  }

  Future<void> dependency(Map source) async {
    final candidates = items
        .where((x) => allowed[source['kind']]!.contains(x['kind']))
        .toList();
    Map? target;
    String mode = 'read';
    final save = await showDialog<bool>(
        context: context,
        builder: (ctx) => StatefulBuilder(
            builder: (ctx, update) => AlertDialog(
                    title: Text('${label(source)} の依存先'),
                    content: Column(mainAxisSize: MainAxisSize.min, children: [
                      DropdownButtonFormField<Map>(
                          isExpanded: true,
                          decoration: const InputDecoration(labelText: '依存先'),
                          items: [
                            for (final x in candidates)
                              DropdownMenuItem(
                                  value: x as Map,
                                  child:
                                      Text('${kinds[x['kind']]} ${label(x)}'))
                          ],
                          onChanged: (v) => update(() => target = v)),
                      if (target?['kind'] == 'table')
                        DropdownButton<String>(
                            value: mode,
                            items: [
                              for (final m in modes.entries)
                                DropdownMenuItem(
                                    value: m.key, child: Text(m.value))
                            ],
                            onChanged: (v) => update(() => mode = v!))
                    ]),
                    actions: [
                      TextButton(
                          onPressed: () => Navigator.pop(ctx),
                          child: const Text('取消')),
                      FilledButton(
                          onPressed: target == null
                              ? null
                              : () => Navigator.pop(ctx, true),
                          child: const Text('保存'))
                    ])));
    if (save == true)
      await refresh({
        'action': 'edge',
        'source': source['id'],
        'target': target!['id'],
        'mode': target!['kind'] == 'table' ? mode : null
      });
  }

  Future<void> paths(Map source) async {
    try {
      final response = await http.get(endpoint('dependencies/${source['id']}'));
      final list = jsonDecode(utf8.decode(response.bodyBytes)) as List;
      if (!mounted) return;
      await showDialog<void>(
          context: context,
          builder: (ctx) => AlertDialog(
                  title: Text('${label(source)} の依存関係'),
                  content: SizedBox(
                      width: 600,
                      child: ListView(shrinkWrap: true, children: [
                        if (list.isEmpty) const Text('依存先なし'),
                        for (final p in list)
                          ListTile(
                              title: Text((p['ids'] as List)
                                  .map((id) => label(item(id)))
                                  .join(' → ')),
                              subtitle: Text(
                                  '${p['ids'].length == 2 ? '直接' : '間接'} ${modes[p['mode']] ?? ''} ${p['cycle'] ? '⚠ 循環参照' : ''}'),
                              trailing: p['ids'].length == 2
                                  ? IconButton(
                                      tooltip: '解除',
                                      icon: const Icon(Icons.link_off),
                                      onPressed: () {
                                        Navigator.pop(ctx);
                                        refresh({
                                          'action': 'unlink',
                                          'source': source['id'],
                                          'target': p['ids'].last
                                        });
                                      })
                                  : null)
                      ])),
                  actions: [
                    TextButton(
                        onPressed: () => Navigator.pop(ctx),
                        child: const Text('閉じる'))
                  ]));
    } catch (e) {
      error(e);
    }
  }

  Widget link(String? url) => url == null
      ? const Text('未登録')
      : TextButton(
          onPressed: () => launchUrl(Uri.parse(url)),
          child: const Text('資料を開く'));

  @override
  Widget build(BuildContext context) {
    final documents =
        (data[sub == null ? 'documents' : 'subdocuments'] ?? []) as List;
    return Scaffold(
        appBar: AppBar(title: const Text('設計書台帳'), actions: [
          IconButton(
              onPressed: () => refresh(), icon: const Icon(Icons.refresh))
        ]),
        body: ListView(padding: const EdgeInsets.all(20), children: [
          if (busy) const LinearProgressIndicator(),
          Wrap(spacing: 8, children: [
            ChoiceChip(
                label: const Text('全体'),
                selected: sub == null,
                onSelected: (_) => setState(() => sub = null)),
            for (final x in groups)
              ChoiceChip(
                  label: Text(label(x)),
                  selected: sub == x['id'],
                  onSelected: (_) => setState(() => sub = x['id'])),
            TextButton.icon(
                onPressed: () => edit(group: true),
                icon: const Icon(Icons.add),
                label: const Text('サブドメイン')),
            if (sub != null) ...[
              IconButton(
                  tooltip: '名称変更',
                  onPressed: () => edit(
                      group: true,
                      original: groups.firstWhere((x) => x['id'] == sub)),
                  icon: const Icon(Icons.edit)),
              IconButton(
                  tooltip: '削除',
                  onPressed: () =>
                      remove(groups.firstWhere((x) => x['id'] == sub), true),
                  icon: const Icon(Icons.delete_outline))
            ]
          ]),
          ExpansionTile(
              title: Text(sub == null ? '共通設計資料' : 'サブドメイン資料'),
              children: [
                for (final name
                    in data[sub == null ? 'domainKinds' : 'subdomainKinds'] ??
                        [])
                  Builder(builder: (_) {
                    final url = documents
                        .where((x) =>
                            x['kind'] == name && x['subdomain_id'] == sub)
                        .firstOrNull?['url'];
                    return ListTile(
                        title: Text(name),
                        subtitle: link(url),
                        trailing: IconButton(
                            onPressed: () => edit(document: name, url: url),
                            icon: const Icon(Icons.edit)));
                  })
              ]),
          const Divider(),
          Wrap(spacing: 8, children: [
            for (final x in kinds.entries)
              ChoiceChip(
                  label: Text(x.value),
                  selected: kind == x.key,
                  onSelected: (_) => setState(() => kind = x.key)),
            FilledButton.icon(
                onPressed: groups.isEmpty ? null : () => edit(),
                icon: const Icon(Icons.add),
                label: const Text('登録'))
          ]),
          if (groups.isEmpty)
            const Padding(
                padding: EdgeInsets.all(16), child: Text('先にサブドメインを登録してください。')),
          for (final x in items.where((x) =>
              x['kind'] == kind && (sub == null || x['subdomain_id'] == sub)))
            Card(
                child: ListTile(
                    title: Text(label(x)),
                    subtitle: Text(groups.firstWhere(
                        (g) => g['id'] == x['subdomain_id'])['name']),
                    trailing: Wrap(children: [
                      link(x['document_url']),
                      if (kind != 'table') ...[
                        IconButton(
                            tooltip: '依存先を登録',
                            onPressed: () => dependency(x),
                            icon: const Icon(Icons.add_link)),
                        IconButton(
                            tooltip: '依存関係一覧',
                            onPressed: () => paths(x),
                            icon: const Icon(Icons.account_tree_outlined))
                      ],
                      IconButton(
                          tooltip: '編集',
                          onPressed: () => edit(original: x),
                          icon: const Icon(Icons.edit)),
                      IconButton(
                          tooltip: '削除',
                          onPressed: () => remove(x, false),
                          icon: const Icon(Icons.delete_outline))
                    ])))
        ]));
  }
}
