import 'package:flutter/material.dart';

import '../models/checkout_model.dart';

class InvoiceScreen extends StatelessWidget {
  final CheckoutResponseModel checkout;

  const InvoiceScreen({
    super.key,
    required this.checkout,
  });

  @override
  Widget build(BuildContext context) {
    final invoice = checkout.invoice;
    final payment = checkout.payment;
    final cart = checkout.cart;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Factura generată'),
      ),
      body: Center(
        child: SizedBox(
          width: 650,
          child: Card(
            margin: const EdgeInsets.all(24),
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: ListView(
                shrinkWrap: true,
                children: [
                  Text(
                    invoice.invoiceNumber,
                    style: const TextStyle(
                      fontSize: 28,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text('Status factură: ${invoice.status}'),
                  Text('Data: ${invoice.issuedAt}'),
                  const Divider(height: 32),

                  Text('User ID: ${invoice.userId}'),
                  Text('Cart ID: ${invoice.cartId}'),
                  Text('Payment ID: ${invoice.paymentId}'),
                  const SizedBox(height: 16),

                  const Text(
                    'Produse',
                    style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 8),

                  ...cart.items.map(
                    (item) => ListTile(
                      contentPadding: EdgeInsets.zero,
                      title: Text(item.productName),
                      subtitle: Text('Cantitate: ${item.quantity}'),
                      trailing: Text(
                        '${item.lineTotal.toStringAsFixed(2)} RON',
                        style: const TextStyle(fontWeight: FontWeight.bold),
                      ),
                    ),
                  ),

                  const Divider(height: 32),

                  row('Subtotal', invoice.subtotal),
                  row('Discount', invoice.discountAmount),
                  row('Total', invoice.totalAmount, bold: true),

                  const Divider(height: 32),

                  Text('Metodă plată: ${payment.paymentMethod}'),
                  Text('Status plată: ${payment.status}'),
                  if (payment.message != null) Text('Mesaj: ${payment.message}'),
                  if (payment.cardLastFour != null)
                    Text('Card last 4: ${payment.cardLastFour}'),
                  if (payment.installments != null)
                    Text('Rate: ${payment.installments} luni'),

                  const SizedBox(height: 24),

                  FilledButton(
                    onPressed: () {
                      Navigator.popUntil(context, (route) => route.isFirst);
                    },
                    child: const Text('Înapoi la produse'),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget row(String label, double value, {bool bold = false}) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            label,
            style: TextStyle(
              fontWeight: bold ? FontWeight.bold : FontWeight.normal,
              fontSize: bold ? 18 : 15,
            ),
          ),
          Text(
            '${value.toStringAsFixed(2)} RON',
            style: TextStyle(
              fontWeight: bold ? FontWeight.bold : FontWeight.normal,
              fontSize: bold ? 18 : 15,
            ),
          ),
        ],
      ),
    );
  }
}