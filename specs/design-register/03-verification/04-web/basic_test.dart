import 'dart:convert';
import 'package:design_register/register_page.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  testWidgets('DR-001 登録・編集・削除を同じIDで確認する', (tester) async {
    final items = <Map<String, dynamic>>[];
    final operations = <String>[];
    final client = MockClient((request) async {
      expect(request.url.path, '/api/register');
      if (request.method == 'POST') {
        final data = jsonDecode(request.body) as Map<String, dynamic>;
        operations.add(data['action'] as String);
        if (data['action'] == 'item') {
          expect(data['subdomain'], 3);
          if (items.isNotEmpty) expect(data['id'], 7);
          items
            ..clear()
            ..add({'id': 7, 'kind': 'screen', 'name': data['name'], 'subdomain_id': 3, 'document_url': null});
        } else {
          expect(data['action'], 'deleteItem');
          expect(data['id'], 7);
          items.clear();
        }
      }
      return http.Response(jsonEncode({
        'subdomains': [{'id': 3, 'name': 'A'}], 'items': items,
        'edges': [], 'documents': [], 'subdocuments': [], 'domainKinds': [], 'subdomainKinds': [],
      }), 200, headers: {'content-type': 'application/json; charset=utf-8'});
    });
    await tester.pumpWidget(MaterialApp(home: RegisterPage(client: client, actions: (_) => const SizedBox())));
    await tester.pumpAndSettle();
    Future<void> tap(String name) async {
      final control = find.text(name);
      await tester.ensureVisible(control);
      await tester.tap(control);
      await tester.pumpAndSettle();
    }
    await tap('#3 A');
    await tap('画面');
    await tap('登録');
    await tester.enterText(find.byType(TextField).first, '作成');
    await tap('保存');
    expect(find.text('#7 作成'), findsOneWidget);
    await tap('編集');
    await tester.enterText(find.byType(TextField).first, '変更');
    await tap('保存');
    expect(find.text('#7 変更'), findsOneWidget);
    await tap('削除');
    await tester.tap(find.descendant(of: find.byType(AlertDialog), matching: find.text('削除')));
    await tester.pumpAndSettle();
    expect(find.text('#7 変更'), findsNothing);
    expect(operations, ['item', 'item', 'deleteItem']);
  });
}
