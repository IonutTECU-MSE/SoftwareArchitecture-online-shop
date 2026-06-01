import 'cart_model.dart';

class PaymentModel {
  final int paymentId;
  final int cartId;
  final int userId;
  final double amount;
  final String paymentMethod;
  final String status;
  final String? message;
  final String? cardLastFour;
  final int? installments;

  PaymentModel({
    required this.paymentId,
    required this.cartId,
    required this.userId,
    required this.amount,
    required this.paymentMethod,
    required this.status,
    this.message,
    this.cardLastFour,
    this.installments,
  });

  factory PaymentModel.fromJson(Map<String, dynamic> json) {
    return PaymentModel(
      paymentId: json['paymentId'],
      cartId: json['cartId'],
      userId: json['userId'],
      amount: (json['amount'] as num).toDouble(),
      paymentMethod: json['paymentMethod'],
      status: json['status'],
      message: json['message'],
      cardLastFour: json['cardLastFour'],
      installments: json['installments'],
    );
  }
}

class InvoiceModel {
  final int invoiceId;
  final String invoiceNumber;
  final int userId;
  final int cartId;
  final int paymentId;
  final String paymentMethod;
  final String paymentStatus;
  final double subtotal;
  final double discountAmount;
  final double totalAmount;
  final String status;
  final String issuedAt;

  InvoiceModel({
    required this.invoiceId,
    required this.invoiceNumber,
    required this.userId,
    required this.cartId,
    required this.paymentId,
    required this.paymentMethod,
    required this.paymentStatus,
    required this.subtotal,
    required this.discountAmount,
    required this.totalAmount,
    required this.status,
    required this.issuedAt,
  });

  factory InvoiceModel.fromJson(Map<String, dynamic> json) {
    return InvoiceModel(
      invoiceId: json['invoiceId'],
      invoiceNumber: json['invoiceNumber'],
      userId: json['userId'],
      cartId: json['cartId'],
      paymentId: json['paymentId'],
      paymentMethod: json['paymentMethod'],
      paymentStatus: json['paymentStatus'],
      subtotal: (json['subtotal'] as num).toDouble(),
      discountAmount: (json['discountAmount'] as num).toDouble(),
      totalAmount: (json['totalAmount'] as num).toDouble(),
      status: json['status'],
      issuedAt: json['issuedAt'],
    );
  }
}

class CheckoutResponseModel {
  final CartModel cart;
  final PaymentModel payment;
  final InvoiceModel invoice;

  CheckoutResponseModel({
    required this.cart,
    required this.payment,
    required this.invoice,
  });

  factory CheckoutResponseModel.fromJson(Map<String, dynamic> json) {
    return CheckoutResponseModel(
      cart: CartModel.fromJson(json['cart']),
      payment: PaymentModel.fromJson(json['payment']),
      invoice: InvoiceModel.fromJson(json['invoice']),
    );
  }
}