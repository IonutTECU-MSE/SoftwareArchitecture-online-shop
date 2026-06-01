import 'package:flutter/material.dart';

import '../models/cart_model.dart';
import '../models/user_model.dart';
import '../services/shop_api_service.dart';
import 'invoice_screen.dart';

class CartScreen extends StatefulWidget {
  final UserModel user;

  const CartScreen({
    super.key,
    required this.user,
  });

  @override
  State<CartScreen> createState() => _CartScreenState();
}

class _CartScreenState extends State<CartScreen> {
  final ShopApiService apiService = ShopApiService();

  CartModel? cart;
  bool isLoading = true;
  bool isCheckingOut = false;
  String? errorMessage;

  String selectedPaymentMethod = 'CASH';

  final TextEditingController cardNumberController =
      TextEditingController(text: '4111111111111111');

  final TextEditingController cardHolderController =
      TextEditingController(text: 'Ionut Tecu');

  final TextEditingController installmentsController =
      TextEditingController(text: '6');

  @override
  void initState() {
    super.initState();
    loadCart();
  }

  Future<void> loadCart() async {
    setState(() {
      isLoading = true;
      errorMessage = null;
    });

    try {
      final loadedCart = await apiService.getCart(userId: widget.user.id);

      setState(() {
        cart = loadedCart;
        isLoading = false;
      });
    } catch (error) {
      setState(() {
        errorMessage = error.toString();
        isLoading = false;
      });
    }
  }
  Future<void> updateQuantity(CartItemModel item, int newQuantity) async {
  try {
    final updatedCart = await apiService.updateCartItemQuantity(
      userId: widget.user.id,
      productId: item.productId,
      quantity: newQuantity,
    );

    setState(() {
      cart = updatedCart;
      errorMessage = null;
    });
  } catch (error) {
    setState(() {
      errorMessage = error.toString();
    });
  }
}

Future<void> removeItem(int productId) async {
  try {
    final updatedCart = await apiService.removeItemFromCart(
      userId: widget.user.id,
      productId: productId,
    );

    setState(() {
      cart = updatedCart;
      errorMessage = null;
    });
  } catch (error) {
    setState(() {
      errorMessage = error.toString();
    });
  }
}

  Future<void> checkout() async {
    setState(() {
      isCheckingOut = true;
      errorMessage = null;
    });

    try {
      final result = await apiService.checkout(
        userId: widget.user.id,
        paymentMethod: selectedPaymentMethod,
        cardNumber: selectedPaymentMethod == 'CARD'
            ? cardNumberController.text.trim()
            : null,
        cardHolder: selectedPaymentMethod == 'CARD'
            ? cardHolderController.text.trim()
            : null,
        installments: selectedPaymentMethod == 'INSTALLMENTS'
            ? int.tryParse(installmentsController.text.trim())
            : null,
      );

      if (!mounted) return;

      Navigator.pushReplacement(
        context,
        MaterialPageRoute(
          builder: (_) => InvoiceScreen(checkout: result),
        ),
      );
    } catch (error) {
      setState(() {
        errorMessage = error.toString();
      });
    } finally {
      setState(() {
        isCheckingOut = false;
      });
    }
  }

  Widget buildSummary(CartModel cart) {
    return Card(
      margin: const EdgeInsets.all(12),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            summaryRow('Subtotal', cart.subtotal),
            summaryRow('Discount ${cart.discountPercent}%', cart.discountAmount),
            const Divider(),
            summaryRow('Total', cart.total, bold: true),
          ],
        ),
      ),
    );
  }

  Widget summaryRow(String label, double value, {bool bold = false}) {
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
  
  Widget buildCartItem(CartItemModel item) {
  return Card(
    margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
    child: Padding(
      padding: const EdgeInsets.all(16),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  item.productName,
                  style: const TextStyle(
                    fontSize: 17,
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 6),
                Text('Preț unitar: ${item.unitPrice.toStringAsFixed(2)} RON'),
                Text('Total linie: ${item.lineTotal.toStringAsFixed(2)} RON'),
              ],
            ),
          ),
          Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              IconButton(
                tooltip: 'Scade cantitatea',
                icon: const Icon(Icons.remove_circle_outline),
                onPressed: () {
                  final newQuantity = item.quantity - 1;

                  if (newQuantity <= 0) {
                    removeItem(item.productId);
                  } else {
                    updateQuantity(item, newQuantity);
                  }
                },
              ),
              SizedBox(
                width: 36,
                child: Center(
                  child: Text(
                    '${item.quantity}',
                    style: const TextStyle(
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
              ),
              IconButton(
                tooltip: 'Crește cantitatea',
                icon: const Icon(Icons.add_circle_outline),
                onPressed: () {
                  updateQuantity(item, item.quantity + 1);
                },
              ),
              const SizedBox(width: 12),
              IconButton(
                tooltip: 'Șterge produsul',
                icon: const Icon(Icons.delete_outline),
                color: Colors.red,
                onPressed: () {
                  removeItem(item.productId);
                },
              ),
            ],
          ),
        ],
      ),
    ),
  );
}

  Widget buildPaymentSection() {
    return Card(
      margin: const EdgeInsets.all(12),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Metoda de plată',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),

            DropdownButtonFormField<String>(
              initialValue: selectedPaymentMethod,
              decoration: const InputDecoration(
                border: OutlineInputBorder(),
                labelText: 'Alege metoda',
              ),
              items: const [
                DropdownMenuItem(value: 'CASH', child: Text('Cash la livrare')),
                DropdownMenuItem(value: 'CARD', child: Text('Card')),
                DropdownMenuItem(value: 'INSTALLMENTS', child: Text('Rate')),
              ],
              onChanged: (value) {
                if (value == null) return;
                setState(() {
                  selectedPaymentMethod = value;
                });
              },
            ),

            if (selectedPaymentMethod == 'CARD') ...[
              const SizedBox(height: 12),
              TextField(
                controller: cardNumberController,
                decoration: const InputDecoration(
                  border: OutlineInputBorder(),
                  labelText: 'Număr card',
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: cardHolderController,
                decoration: const InputDecoration(
                  border: OutlineInputBorder(),
                  labelText: 'Nume deținător card',
                ),
              ),
            ],

            if (selectedPaymentMethod == 'INSTALLMENTS') ...[
              const SizedBox(height: 12),
              TextField(
                controller: installmentsController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(
                  border: OutlineInputBorder(),
                  labelText: 'Număr rate',
                ),
              ),
            ],

            const SizedBox(height: 16),

            if (errorMessage != null)
              Padding(
                padding: const EdgeInsets.only(bottom: 12),
                child: Text(
                  errorMessage!,
                  style: const TextStyle(color: Colors.red),
                ),
              ),

            SizedBox(
              width: double.infinity,
              child: FilledButton.icon(
                onPressed: isCheckingOut ? null : checkout,
                icon: const Icon(Icons.receipt_long),
                label: Text(
                  isCheckingOut ? 'Se procesează...' : 'Finalizează comanda',
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  @override
  void dispose() {
    cardNumberController.dispose();
    cardHolderController.dispose();
    installmentsController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final currentCart = cart;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Coșul meu'),
        actions: [
          IconButton(
            onPressed: loadCart,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: isLoading
          ? const Center(child: CircularProgressIndicator())
          : errorMessage != null && currentCart == null
              ? Center(
                  child: Text(
                    errorMessage!,
                    style: const TextStyle(color: Colors.red),
                  ),
                )
              : currentCart == null || currentCart.items.isEmpty
                  ? const Center(
                      child: Text('Coșul este gol.'),
                    )
                  : ListView(
                      children: [
                        ...currentCart.items.map(buildCartItem),
                        buildSummary(currentCart),
                        buildPaymentSection(),
                      ],
                    ),
    );
  }
}