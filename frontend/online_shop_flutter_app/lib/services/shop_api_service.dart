import 'dart:convert';

import 'package:http/http.dart' as http;

import '../core/api_config.dart';
import '../models/product_model.dart';
import '../models/user_model.dart';
import '../models/cart_model.dart';
import '../models/checkout_model.dart';

class ShopApiService {
  Future<UserModel> login({
  required String email,
  required String password,
}) async {
  final response = await http.post(
    Uri.parse('${ApiConfig.baseUrl}/login'),
    headers: {'Content-Type': 'application/json'},
    body: jsonEncode({
      'email': email,
      'password': password,
    }),
  );

  if (response.statusCode == 200) {
    return UserModel.fromJson(jsonDecode(response.body));
  }

  throw Exception(extractErrorMessage(response.body));
}
  Future<List<ProductModel>> getProducts() async {
    final response = await http.get(Uri.parse('${ApiConfig.baseUrl}/products'));

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((item) => ProductModel.fromJson(item)).toList();
    }

    throw Exception('Could not load products: ${response.body}');
  }

  Future<void> addItemToCart({
    required int userId,
    required int productId,
    required int quantity,
  }) async {
    final response = await http.post(
      Uri.parse('${ApiConfig.baseUrl}/cart/$userId/items'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'productId': productId, 'quantity': quantity}),
    );

    if (response.statusCode != 200) {
      throw Exception('Could not add item to cart: ${response.body}');
    }
  }

  Future<CartModel> getCart({required int userId}) async {
    final response = await http.get(
      Uri.parse('${ApiConfig.baseUrl}/cart/$userId'),
    );

    if (response.statusCode == 200) {
      return CartModel.fromJson(jsonDecode(response.body));
    }

    throw Exception('Could not load cart: ${response.body}');
  }

  Future<CheckoutResponseModel> checkout({
    required int userId,
    required String paymentMethod,
    String? cardNumber,
    String? cardHolder,
    int? installments,
  }) async {
    final response = await http.post(
      Uri.parse('${ApiConfig.baseUrl}/checkout'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({
        'userId': userId,
        'paymentMethod': paymentMethod,
        'cardNumber': cardNumber,
        'cardHolder': cardHolder,
        'installments': installments,
      }),
    );

    if (response.statusCode == 200) {
      return CheckoutResponseModel.fromJson(jsonDecode(response.body));
    }

    throw Exception('Checkout failed: ${response.body}');
  }

  Future<CartModel> updateCartItemQuantity({
    required int userId,
    required int productId,
    required int quantity,
  }) async {
    final response = await http.put(
      Uri.parse('${ApiConfig.baseUrl}/cart/$userId/items/$productId/quantity'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'quantity': quantity}),
    );

    if (response.statusCode == 200) {
      return CartModel.fromJson(jsonDecode(response.body));
    }

    throw Exception('Could not update quantity: ${response.body}');
  }
Future<UserModel> register({
  required String fullName,
  required String email,
  required String password,
  required String role,
  required int discountPercent,
}) async {
  final response = await http.post(
    Uri.parse('${ApiConfig.baseUrl}/register'),
    headers: {'Content-Type': 'application/json'},
    body: jsonEncode({
      'fullName': fullName,
      'email': email,
      'password': password,
      'role': role,
      'discountPercent': discountPercent,
    }),
  );

  if (response.statusCode == 200) {
    return UserModel.fromJson(jsonDecode(response.body));
  }

  throw Exception(extractErrorMessage(response.body));
}
  Future<CartModel> removeItemFromCart({
    required int userId,
    required int productId,
  }) async {
    final response = await http.delete(
      Uri.parse('${ApiConfig.baseUrl}/cart/$userId/items/$productId'),
    );

    if (response.statusCode == 200) {
      return CartModel.fromJson(jsonDecode(response.body));
    }

    throw Exception('Could not remove item: ${response.body}');
  }

  String extractErrorMessage(String responseBody) {
    try {
      final decoded = jsonDecode(responseBody);

      if (decoded is Map<String, dynamic>) {
        final message = decoded['message'];

        if (message == null) {
          return responseBody;
        }

        if (message is String) {
          try {
            final innerDecoded = jsonDecode(message);

            if (innerDecoded is Map<String, dynamic> &&
                innerDecoded['message'] != null) {
              return innerDecoded['message'].toString();
            }
          } catch (_) {
            return message;
          }

          return message;
        }
      }

      return responseBody;
    } catch (_) {
      return responseBody;
    }
  }
}
