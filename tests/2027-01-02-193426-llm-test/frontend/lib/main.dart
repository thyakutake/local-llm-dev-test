import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'package:url_launcher/url_launcher.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: '設計書台帳',
      theme: ThemeData(
        primarySwatch: Colors.blue,
      ),
      home: const RegisterPage(),
    );
  }
}

class RegisterPage extends StatefulWidget {
  const RegisterPage({Key? key}) : super(key: key);

  @override
  State<RegisterPage> createState() => _RegisterPageState();
}

class _RegisterPageState extends State<RegisterPage> {
  List<dynamic> items = [];
  List<dynamic> subdomains = [];
  List<dynamic> edges = [];
  List<dynamic> documents = [];
  List<dynamic> subdocuments = [];
  List<String> domainKinds = [];
  List<String> subdomainKinds = [];

  late String apiUrl = 'http://localhost:8080/api/register';

  @override
  void initState() {
    super.initState();
    _fetchData();
  }

  Future<void> _fetchData() async {
    try {
      final response = await http.get(Uri.parse(apiUrl));
      if (response.statusCode == 200) {
        final data = json.decode(response.body);
        setState(() {
          items = data['items'] ?? [];
          subdomains = data['subdomains'] ?? [];
          edges = data['edges'] ?? [];
          documents = data['documents'] ?? [];
          subdocuments = data['subdocuments'] ?? [];
          domainKinds = data['domainKinds'] ?? [];
          subdomainKinds = data['subdomainKinds'] ?? [];
        });
      }
    } catch (e) {
      print('Error fetching data: $e');
    }
  }

  Future<void> _saveItem(Map<String, dynamic> itemData) async {
    try {
      final response = await http.post(
        Uri.parse('$apiUrl'),
        headers: {'Content-Type': 'application/json'},
        body: json.encode({
          'action': 'item',
          'id': itemData['id'],
          'kind': itemData['kind'],
          'name': itemData['name'],
          'subdomain': itemData['subdomain'],
          'url': itemData['url'],
        }),
      );

      if (response.statusCode == 200) {
        _fetchData();
      }
    } catch (e) {
      print('Error saving item: $e');
    }
  }

  Future<void> _deleteItem(int id) async {
    try {
      final response = await http.post(
        Uri.parse('$apiUrl'),
        headers: {'Content-Type': 'application/json'},
        body: json.encode({
          'action': 'deleteItem',
          'id': id,
        }),
      );

      if (response.statusCode == 200) {
        _fetchData();
      }
    } catch (e) {
      print('Error deleting item: $e');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('設計書台帳'),
      ),
      body: Column(
        children: [
          // 所属選択
          Container(
            padding: const EdgeInsets.all(10),
            child: DropdownButton<String>(
              value: subdomains.isNotEmpty ? subdomains[0]['name'] : null,
              items: subdomains.map((subdomain) {
                return DropdownMenuItem<String>(
                  value: subdomain['name'],
                  child: Text(subdomain['name']),
                );
              }).toList(),
              onChanged: (value) {
                // ここに所属変更時の処理を追加
              },
            ),
          ),
          Expanded(
            child: ListView.builder(
              itemCount: items.length,
              itemBuilder: (context, index) {
                final item = items[index];
                return Card(
                  child: ListTile(
                    title: Text(item['name']),
                    subtitle: Text('ID: ${item['id']}'),
                    trailing: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        IconButton(
                          icon: const Icon(Icons.edit),
                          onPressed: () {
                            _showEditDialog(item);
                          },
                          tooltip: '編集',
                        ),
                        IconButton(
                          icon: const Icon(Icons.delete),
                          onPressed: () {
                            _showDeleteConfirmationDialog(item['id']);
                          },
                          tooltip: '削除',
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
          ),
          // 新規登録ボタン
          FloatingActionButton(
            onPressed: _showAddDialog,
            child: const Icon(Icons.add),
            tooltip: '登録',
          ),
        ],
      ),
    );
  }

  void _showAddDialog() {
    _showEditDialog(null);
  }

  void _showEditDialog(dynamic item) {
    final TextEditingController nameController = TextEditingController(
        text: item != null ? item['name'] : '');
    final TextEditingController urlController = TextEditingController(
        text: item != null ? item['document_url'] : '');
    int? selectedSubdomainId;

    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: Text(item == null ? '新規登録' : '編集'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              // 種類選択
              DropdownButton<String>(
                value: item != null ? item['kind'] : null,
                items: const [
                  DropdownMenuItem(value: 'screen', child: Text('画面')),
                  DropdownMenuItem(value: 'batch', child: Text('バッチ')),
                  DropdownMenuItem(value: 'api', child: Text('API')),
                  DropdownMenuItem(value: 'table', child: Text('テーブル')),
                ],
                onChanged: (value) {
                  // 種類変更時の処理
                },
              ),
              const SizedBox(height: 10),
              TextField(
                controller: nameController,
                decoration: const InputDecoration(labelText: '名称'),
              ),
              const SizedBox(height: 10),
              // 所属サブドメイン選択
              DropdownButton<int>(
                value: selectedSubdomainId,
                items: subdomains.map((subdomain) {
                  return DropdownMenuItem<int>(
                    value: subdomain['id'],
                    child: Text(subdomain['name']),
                  );
                }).toList(),
                onChanged: (value) {
                  setState(() {
                    selectedSubdomainId = value;
                  });
                },
              ),
              const SizedBox(height: 10),
              TextField(
                controller: urlController,
                decoration: const InputDecoration(labelText: '設計資料URL（任意）'),
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: const Text('取消'),
            ),
            TextButton(
              onPressed: () {
                // 保存処理
                Map<String, dynamic> itemData = {
                  'id': item?['id'],
                  'kind': item?['kind'],
                  'name': nameController.text,
                  'subdomain': selectedSubdomainId,
                  'url': urlController.text,
                };
                _saveItem(itemData);
                Navigator.of(context).pop();
              },
              child: const Text('保存'),
            ),
          ],
        );
      },
    );
  }

  void _showDeleteConfirmationDialog(int id) {
    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('削除確認'),
          content: const Text('本当に削除しますか？'),
          actions: [
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: const Text('取消'),
            ),
            TextButton(
              onPressed: () {
                _deleteItem(id);
                Navigator.of(context).pop();
              },
              child: const Text('削除'),
            ),
          ],
        );
      },
    );
  }
}