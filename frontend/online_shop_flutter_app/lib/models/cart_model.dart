class CartItemModel {
  final int productId;
  final String productName;
  final double unitPrice;
  final int quantity;
  final double lineTotal;

  CartItemModel({
    required this.productId,
    required this.productName,
    required this.unitPrice,
    required this.quantity,
    required this.lineTotal,
  });

  factory CartItemModel.fromJson(Map<String, dynamic> json) {
    return CartItemModel(
      productId: json['productId'],
      productName: json['productName'],
      unitPrice: (json['unitPrice'] as num).toDouble(),
      quantity: json['quantity'],
      lineTotal: (json['lineTotal'] as num).toDouble(),
    );
  }
}

class CartModel {
  final int cartId;
  final int userId;
  final int discountPercent;
  final double subtotal;
  final double discountAmount;
  final double total;
  final List<CartItemModel> items;

  CartModel({
    required this.cartId,
    required this.userId,
    required this.discountPercent,
    required this.subtotal,
    required this.discountAmount,
    required this.total,
    required this.items,
  });

  factory CartModel.fromJson(Map<String, dynamic> json) {
    final List<dynamic> itemsJson = json['items'] ?? [];

    return CartModel(
      cartId: json['cartId'],
      userId: json['userId'],
      discountPercent: json['discountPercent'],
      subtotal: (json['subtotal'] as num).toDouble(),
      discountAmount: (json['discountAmount'] as num).toDouble(),
      total: (json['total'] as num).toDouble(),
      items: itemsJson.map((item) => CartItemModel.fromJson(item)).toList(),
    );
  }
}