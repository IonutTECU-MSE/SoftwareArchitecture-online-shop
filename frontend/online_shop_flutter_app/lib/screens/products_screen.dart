import 'package:flutter/material.dart';

import '../models/product_model.dart';
import '../models/user_model.dart';
import '../services/shop_api_service.dart';
import 'cart_screen.dart';

class ProductsScreen extends StatefulWidget {
  final UserModel user;

  const ProductsScreen({
    super.key,
    required this.user,
  });

  @override
  State<ProductsScreen> createState() => _ProductsScreenState();
}

class _ProductsScreenState extends State<ProductsScreen> {
  final ShopApiService apiService = ShopApiService();

  List<ProductModel> allProducts = [];
  List<ProductModel> filteredProducts = [];

  bool isLoading = true;
  bool onlyInStock = false;

  String selectedCategory = 'All';
  String selectedSort = 'Name A-Z';
  String searchText = '';

  final List<String> sortOptions = [
    'Name A-Z',
    'Price Low-High',
    'Price High-Low',
    'Stock High-Low',
  ];

  @override
  void initState() {
    super.initState();
    loadProducts();
  }

  Future<void> loadProducts() async {
    try {
      final products = await apiService.getProducts();

      setState(() {
        allProducts = products;
        filteredProducts = products;
        isLoading = false;
      });

      applyFilters();
    } catch (error) {
      setState(() {
        isLoading = false;
      });

      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Eroare produse: $error')),
      );
    }
  }

  List<String> get categories {
    final categorySet = allProducts.map((p) => p.category).toSet().toList();
    categorySet.sort();
    return ['All', ...categorySet];
  }

  void applyFilters() {
    List<ProductModel> result = List.from(allProducts);

    if (selectedCategory != 'All') {
      result = result
          .where((product) => product.category == selectedCategory)
          .toList();
    }

    if (searchText.trim().isNotEmpty) {
      final query = searchText.toLowerCase();

      result = result
          .where(
            (product) =>
                product.name.toLowerCase().contains(query) ||
                product.description.toLowerCase().contains(query),
          )
          .toList();
    }

    if (onlyInStock) {
      result = result.where((product) => product.inStock).toList();
    }

    if (selectedSort == 'Name A-Z') {
      result.sort((a, b) => a.name.compareTo(b.name));
    }

    if (selectedSort == 'Price Low-High') {
      result.sort((a, b) => a.price.compareTo(b.price));
    }

    if (selectedSort == 'Price High-Low') {
      result.sort((a, b) => b.price.compareTo(a.price));
    }

    if (selectedSort == 'Stock High-Low') {
      result.sort((a, b) => b.stockQuantity.compareTo(a.stockQuantity));
    }

    setState(() {
      filteredProducts = result;
    });
  }

  Future<void> addToCart(ProductModel product) async {
    try {
      await apiService.addItemToCart(
        userId: widget.user.id,
        productId: product.id,
        quantity: 1,
      );

      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('${product.name} a fost adăugat în coș.'),
        ),
      );
    } catch (error) {
      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Nu s-a putut adăuga în coș: $error'),
        ),
      );
    }
  }

  Widget buildFilters() {
    return Card(
      margin: const EdgeInsets.all(12),
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Wrap(
          spacing: 12,
          runSpacing: 12,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            SizedBox(
              width: 260,
              child: TextField(
                decoration: const InputDecoration(
                  labelText: 'Caută produs',
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.search),
                ),
                onChanged: (value) {
                  searchText = value;
                  applyFilters();
                },
              ),
            ),
            SizedBox(
              width: 220,
              child: DropdownButtonFormField<String>(
                initialValue: selectedCategory,
                decoration: const InputDecoration(
                  labelText: 'Categorie',
                  border: OutlineInputBorder(),
                ),
                items: categories
                    .map(
                      (category) => DropdownMenuItem(
                        value: category,
                        child: Text(category),
                      ),
                    )
                    .toList(),
                onChanged: (value) {
                  if (value == null) return;
                  selectedCategory = value;
                  applyFilters();
                },
              ),
            ),
            SizedBox(
              width: 220,
              child: DropdownButtonFormField<String>(
                initialValue: selectedSort,
                decoration: const InputDecoration(
                  labelText: 'Sortare',
                  border: OutlineInputBorder(),
                ),
                items: sortOptions
                    .map(
                      (sort) => DropdownMenuItem(
                        value: sort,
                        child: Text(sort),
                      ),
                    )
                    .toList(),
                onChanged: (value) {
                  if (value == null) return;
                  selectedSort = value;
                  applyFilters();
                },
              ),
            ),
            Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                const Text('Doar în stoc'),
                Switch(
                  value: onlyInStock,
                  onChanged: (value) {
                    onlyInStock = value;
                    applyFilters();
                  },
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

 Widget buildProductCard(ProductModel product) {
   return Card(
     margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
     child: Padding(
       padding: const EdgeInsets.all(16),
       child: Row(
         crossAxisAlignment: CrossAxisAlignment.start,
         children: [
           Expanded(
             child: Column(
               crossAxisAlignment: CrossAxisAlignment.start,
               children: [
                 Text(
                   product.name,
                   style: const TextStyle(
                     fontSize: 18,
                     fontWeight: FontWeight.bold,
                   ),
                 ),
                 const SizedBox(height: 8),
                 Text(product.description),
                 const SizedBox(height: 4),
                 Text('Categorie: ${product.category}'),
                 Text('Stoc: ${product.stockQuantity}'),
               ],
             ),
           ),
           const SizedBox(width: 16),
           SizedBox(
             width: 150,
             child: Column(
               crossAxisAlignment: CrossAxisAlignment.end,
               mainAxisSize: MainAxisSize.min,
               children: [
                 Text(
                   '${product.price.toStringAsFixed(2)} RON',
                   style: const TextStyle(
                     fontWeight: FontWeight.bold,
                   ),
                 ),
                 const SizedBox(height: 12),
                 SizedBox(
                   width: 100,
                   child: FilledButton(
                     onPressed: product.inStock ? () => addToCart(product) : null,
                     child: const Text('Add'),
                   ),
                 ),
               ],
             ),
           ),
         ],
       ),
     ),
   );
 }

  @override
  Widget build(BuildContext context) {
    final user = widget.user;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Online Shop - Products'),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 8),
            child: Center(
              child: Text(
                '${user.fullName} | ${user.role} | Discount ${user.discountPercent}%',
              ),
            ),
          ),
          IconButton(
            tooltip: 'Coș',
            icon: const Icon(Icons.shopping_cart),
            onPressed: () {
              Navigator.push(
                context,
                MaterialPageRoute(
                  builder: (_) => CartScreen(user: user),
                ),
              );
            },
          ),
          const SizedBox(width: 8),
        ],
      ),
      body: isLoading
          ? const Center(child: CircularProgressIndicator())
          : Column(
              children: [
                buildFilters(),
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  child: Align(
                    alignment: Alignment.centerLeft,
                    child: Text(
                      'Produse afișate: ${filteredProducts.length}',
                      style: const TextStyle(fontWeight: FontWeight.bold),
                    ),
                  ),
                ),
                Expanded(
                  child: filteredProducts.isEmpty
                      ? const Center(
                          child: Text('Nu există produse pentru filtrul ales.'),
                        )
                      : ListView.builder(
                          itemCount: filteredProducts.length,
                          itemBuilder: (context, index) {
                            return buildProductCard(filteredProducts[index]);
                          },
                        ),
                ),
              ],
            ),
    );
  }
}