import 'dart:convert';
import 'package:design_register/main.dart' as app;
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  testWidgets('依存関係一覧に循環警告と通常経路を共に表示する', (tester) async {
    final requests = <String>[];
    final client = MockClient((request) async {
      requests.add(request.url.path);
      expect(request.method, 'GET');
      final Object data;
      if (request.url.path == '/api/register') {
        data = {
          'subdomains': [{'id': 3, 'name': 'A'}],
          'items': [
            {'id': 1, 'name': '検索', 'kind': 'api', 'subdomain_id': 3, 'document_url': null},
            {'id': 2, 'name': '伝票', 'kind': 'table', 'subdomain_id': 3, 'document_url': null},
          ],
          'edges': [], 'documents': [], 'subdocuments': [], 'domainKinds': [], 'subdomainKinds': [],
        };
      } else {
        expect(request.url.path, '/api/dependencies/1');
        data = [
          {'ids': [1, 1], 'cycle': true, 'mode': null},
          {'ids': [1, 2], 'cycle': false, 'mode': 'read'},
        ];
      }
      return http.Response(jsonEncode(data), 200, headers: {'content-type': 'application/json; charset=utf-8'});
    });
    await tester.pumpWidget(app.registerApp(client, (_) async => true));
    await tester.pumpAndSettle();
    for (final label in ['#3 A', 'API', '依存関係一覧']) {
      final button = find.text(label);
      await tester.ensureVisible(button);
      await tester.tap(button);
      await tester.pumpAndSettle();
    }
    expect(requests, contains('/api/dependencies/1'));
    expect(find.textContaining('循環参照'), findsWidgets);
    expect(find.textContaining('#2 伝票'), findsWidgets);
    await tester.tap(find.text('閉じる'));
    await tester.pumpAndSettle();
    expect(find.textContaining('循環参照'), findsNothing);
  });
}
