import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

// Define models directly in the file since models.dart doesn't exist
class Subdomain {
  final String id;
  final String name;

  Subdomain({required this.id, required this.name});

  factory Subdomain.fromJson(Map<String, dynamic> json) {
    return Subdomain(
      id: json['id'],
      name: json['name'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
    };
  }
}

class Item {
  final String id;
  final String kind;
  final String name;
  final String subdomainId;
  final String? documentUrl;

  Item({
    required this.id,
    required this.kind,
    required this.name,
    required this.subdomainId,
    this.documentUrl,
  });

  factory Item.fromJson(Map<String, dynamic> json) {
    return Item(
      id: json['id'],
      kind: json['kind'],
      name: json['name'],
      subdomainId: json['subdomain_id'],
      documentUrl: json['document_url'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'kind': kind,
      'name': name,
      'subdomain_id': subdomainId,
      'document_url': documentUrl,
    };
  }
}

class Edge {
  final String id;
  final String sourceId;
  final String targetId;
  final String? accessMode;

  Edge({
    required this.id,
    required this.sourceId,
    required this.targetId,
    this.accessMode,
  });

  factory Edge.fromJson(Map<String, dynamic> json) {
    return Edge(
      id: json['id'],
      sourceId: json['source_id'],
      targetId: json['target_id'],
      accessMode: json['access_mode'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'source_id': sourceId,
      'target_id': targetId,
      'access_mode': accessMode,
    };
  }
}

class RegisterPage extends StatefulWidget {
  final http.Client client;
  final Widget Function(Map<String, dynamic> item) actions;

  const RegisterPage({
    required this.client,
    required this.actions,
  });

  @override
  State<RegisterPage> createState() => _RegisterPageState();
}

class _RegisterPageState extends State<RegisterPage> {
  List<Subdomain> subdomains = [];
  List<Item> items = [];
  List<Edge> edges = [];
  Map<String, String> documents = {};
  Map<String, String> subdocuments = {};
  List<String> domainKinds = [];
  List<String> subdomainKinds = [];

  // For registration/editing
  String? selectedSubdomainId;
  String? selectedItemKind;
  String? itemName;
  String? itemUrl;
  Item? editingItem;
  bool isEditing = false;

  // For delete confirmation
  Item? deletingItem;

  @override
  void initState() {
    super.initState();
    _fetchData();
  }

  Future<void> _fetchData() async {
    try {
      final response = await widget.client.get(
        Uri.base.resolve('/api/register'),
      );

      if (response.statusCode == 200) {
        final data = json.decode(response.body);
        setState(() {
          subdomains = (data['subdomains'] as List)
              .map((e) => Subdomain.fromJson(e))
              .toList();
          items = (data['items'] as List)
              .map((e) => Item.fromJson(e))
              .toList();
          edges = (data['edges'] as List)
              .map((e) => Edge.fromJson(e))
              .toList();
          documents = Map.from(data['documents']);
          subdocuments = Map.from(data['subdocuments']);
          domainKinds = List<String>.from(data['domainKinds']);
          subdomainKinds = List<String>.from(data['subdomainKinds']);
        });
      } else {
        // Handle error
        print('Failed to load data: ${response.statusCode}');
      }
    } catch (e) {
      print('Error fetching data: $e');
    }
  }

  Future<void> _saveItem() async {
    if (itemName == null || itemName!.isEmpty) return;

    final Map<String, dynamic> payload = {
      'action': isEditing ? 'item' : 'createItem',
      if (isEditing) 'id': editingItem!.id,
      'kind': selectedItemKind,
      'name': itemName!,
      'subdomain': selectedSubdomainId,
      if (itemUrl != null && itemUrl!.isNotEmpty) 'url': itemUrl!,
    };

    try {
      final response = await widget.client.post(
        Uri.base.resolve('/api/register'),
        headers: {'Content-Type': 'application/json'},
        body: json.encode(payload),
      );

      if (response.statusCode == 200) {
        final updatedData = json.decode(response.body);
        setState(() {
          items = (updatedData['items'] as List)
              .map((e) => Item.fromJson(e))
              .toList();
          subdomains = (updatedData['subdomains'] as List)
              .map((e) => Subdomain.fromJson(e))
              .toList();
        });
        _resetForm();
      } else {
        print('Failed to save item: ${response.statusCode}');
      }
    } catch (e) {
      print('Error saving item: $e');
    }
  }

  Future<void> _deleteItem(Item item) async {
    final Map<String, dynamic> payload = {
      'action': 'deleteItem',
      'id': item.id,
    };

    try {
      final response = await widget.client.post(
        Uri.base.resolve('/api/register'),
        headers: {'Content-Type': 'application/json'},
        body: json.encode(payload),
      );

      if (response.statusCode == 200) {
        final updatedData = json.decode(response.body);
        setState(() {
          items = (updatedData['items'] as List)
              .map((e) => Item.fromJson(e))
              .toList();
        });
      } else {
        print('Failed to delete item: ${response.statusCode}');
      }
    } catch (e) {
      print('Error deleting item: $e');
    }
  }

  void _resetForm() {
    setState(() {
      selectedSubdomainId = null;
      selectedItemKind = null;
      itemName = null;
      itemUrl = null;
      editingItem = null;
      isEditing = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('設計書台帳'),
      ),
      body: Column(
        children: [
          // Registration Form
          Padding(
            padding: const EdgeInsets.all(16.0),
            child: Card(
              child: Padding(
                padding: const EdgeInsets.all(16.0),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('登録・編集', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                    SizedBox(height: 10),
                    // Name
                    TextField(
                      decoration: InputDecoration(labelText: '名称'),
                      onChanged: (value) {
                        setState(() {
                          itemName = value;
                        });
                      },
                    ),
                    SizedBox(height: 10),
                    // Subdomain selection
                    Text('所属'),
                    ...subdomains.map((subdomain) {
                      return CheckboxListTile(
                        title: Text('#${subdomain.id} ${subdomain.name}'),
                        value: selectedSubdomainId == subdomain.id,
                        onChanged: (value) {
                          setState(() {
                            if (value!) {
                              selectedSubdomainId = subdomain.id;
                            } else {
                              selectedSubdomainId = null;
                            }
                          });
                        },
                      );
                    }).toList(),
                    SizedBox(height: 10),
                    // Kind selection
                    Text('種類'),
                    ...['screen', 'batch', 'api', 'table'].map((kind) {
                      return CheckboxListTile(
                        title: Text(kind),
                        value: selectedItemKind == kind,
                        onChanged: (value) {
                          setState(() {
                            if (value!) {
                              selectedItemKind = kind;
                            } else {
                              selectedItemKind = null;
                            }
                          });
                        },
                      );
                    }).toList(),
                    SizedBox(height: 10),
                    // URL
                    TextField(
                      decoration: InputDecoration(labelText: '設計資料URL（任意）'),
                      onChanged: (value) {
                        setState(() {
                          itemUrl = value;
                        });
                      },
                    ),
                    SizedBox(height: 10),
                    // Buttons
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                      children: [
                        ElevatedButton(
                          onPressed: _resetForm,
                          child: Text('取消'),
                        ),
                        ElevatedButton(
                          onPressed: isEditing ? _saveItem : null,
                          child: Text(isEditing ? '保存' : '登録'),
                        ),
                      ],
                    )
                  ],
                ),
              ),
            ),
          ),
          // Items list
          Expanded(
            child: ListView.builder(
              itemCount: items.length,
              itemBuilder: (context, index) {
                final item = items[index];
                return Card(
                  child: ListTile(
                    title: Text('#${item.id} ${item.name}'),
                    subtitle: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('種類: ${item.kind}'),
                        Text('所属: #${item.subdomainId}'),
                        if (item.documentUrl != null && item.documentUrl!.isNotEmpty)
                          Text('資料URL: ${item.documentUrl}'),
                      ],
                    ),
                    trailing: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        IconButton(
                          icon: Icon(Icons.edit),
                          onPressed: () {
                            setState(() {
                              editingItem = item;
                              isEditing = true;
                              selectedItemKind = item.kind;
                              itemName = item.name;
                              selectedSubdomainId = item.subdomainId;
                              itemUrl = item.documentUrl;
                            });
                          },
                        ),
                        IconButton(
                          icon: Icon(Icons.delete),
                          onPressed: () {
                            setState(() {
                              deletingItem = item;
                            });
                            showDialog(
                              context: context,
                              builder: (context) => AlertDialog(
                                title: Text('削除確認'),
                                content: Text('本当に削除しますか？'),
                                actions: [
                                  TextButton(
                                    onPressed: () {
                                      Navigator.of(context).pop();
                                    },
                                    child: Text('キャンセル'),
                                  ),
                                  TextButton(
                                    onPressed: () {
                                      _deleteItem(item);
                                      Navigator.of(context).pop();
                                    },
                                    child: Text('削除'),
                                  ),
                                ],
                              ),
                            );
                          },
                        ),
                        widget.actions(item.toJson()),
                      ],
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
