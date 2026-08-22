package com.example.smartbillingsystem1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbillingsystem1.data.repository.ProductRepository
import com.example.smartbillingsystem1.domain.model.GstRate
import com.example.smartbillingsystem1.domain.model.Product
import com.example.smartbillingsystem1.domain.model.ProductCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val availableCategories: List<String> = listOf("All") + ProductCategory.entries.filter { it != ProductCategory.ALL }.map { it.displayName },
    val isAddEditDialogOpen: Boolean = false,
    val editingProduct: Product? = null,
    val isDeleteDialogOpen: Boolean = false,
    val productToDelete: Product? = null,
    val errorMessage: String? = null
)

class ProductViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _dialogState = MutableStateFlow(DialogState())

    private data class DialogState(
        val isAddEditOpen: Boolean = false,
        val editingProduct: Product? = null,
        val isDeleteOpen: Boolean = false,
        val productToDelete: Product? = null,
        val errorMessage: String? = null
    )

    val uiState: StateFlow<ProductUiState> = combine(
        productRepository.getAllProducts(),
        _searchQuery,
        _selectedCategory,
        _dialogState
    ) { allProducts, query, category, dialog ->
        val filtered = allProducts.filter { product ->
            val matchesCategory = (category == "All" || product.category.equals(category, ignoreCase = true))
            val matchesQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true) ||
                    product.barcode.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        // Dynamically collect any custom categories added
        val dynamicCategories = (listOf("All") + (allProducts.map { it.category } + ProductCategory.entries.filter { it != ProductCategory.ALL }.map { it.displayName }).distinct()).sorted()

        ProductUiState(
            products = filtered,
            searchQuery = query,
            selectedCategory = category,
            availableCategories = dynamicCategories,
            isAddEditDialogOpen = dialog.isAddEditOpen,
            editingProduct = dialog.editingProduct,
            isDeleteDialogOpen = dialog.isDeleteOpen,
            productToDelete = dialog.productToDelete,
            errorMessage = dialog.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProductUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: String) {
        _selectedCategory.value = category
    }

    fun openAddProductDialog() {
        _dialogState.value = DialogState(
            isAddEditOpen = true,
            editingProduct = null,
            errorMessage = null
        )
    }

    fun openEditProductDialog(product: Product) {
        _dialogState.value = DialogState(
            isAddEditOpen = true,
            editingProduct = product,
            errorMessage = null
        )
    }

    fun openDeleteDialog(product: Product) {
        _dialogState.value = DialogState(
            isDeleteOpen = true,
            productToDelete = product
        )
    }

    fun closeDialogs() {
        _dialogState.value = DialogState()
    }

    fun saveProduct(
        name: String,
        priceStr: String,
        stockStr: String,
        category: String,
        gstRate: Double,
        barcode: String
    ): Boolean {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _dialogState.value = _dialogState.value.copy(errorMessage = "Product name is required")
            return false
        }

        val price = priceStr.toDoubleOrNull()
        if (price == null || price <= 0.0) {
            _dialogState.value = _dialogState.value.copy(errorMessage = "Please enter a valid price greater than ₹0")
            return false
        }

        val stock = stockStr.toIntOrNull()
        if (stock == null || stock < 0) {
            _dialogState.value = _dialogState.value.copy(errorMessage = "Please enter a valid stock quantity (0 or more)")
            return false
        }

        if (category.trim().isEmpty()) {
            _dialogState.value = _dialogState.value.copy(errorMessage = "Please select or enter a category")
            return false
        }

        if (gstRate !in GstRate.allRates) {
            _dialogState.value = _dialogState.value.copy(errorMessage = "Please select a standard GST slab")
            return false
        }

        val currentEditing = _dialogState.value.editingProduct
        viewModelScope.launch {
            if (currentEditing != null) {
                val updated = currentEditing.copy(
                    name = trimmedName,
                    price = price,
                    stockQuantity = stock,
                    category = category.trim(),
                    gstRate = gstRate,
                    barcode = barcode.trim(),
                    updatedAt = System.currentTimeMillis()
                )
                productRepository.updateProduct(updated)
            } else {
                val newProduct = Product(
                    name = trimmedName,
                    price = price,
                    stockQuantity = stock,
                    category = category.trim(),
                    gstRate = gstRate,
                    barcode = barcode.trim()
                )
                productRepository.addProduct(newProduct)
            }
            closeDialogs()
        }
        return true
    }

    fun confirmDeleteProduct() {
        val product = _dialogState.value.productToDelete ?: return
        viewModelScope.launch {
            productRepository.deleteProduct(product)
            closeDialogs()
        }
    }
}
