package com.example.smartbillingsystem1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbillingsystem1.data.repository.BillingRepository
import com.example.smartbillingsystem1.data.repository.ProductRepository
import com.example.smartbillingsystem1.domain.calculator.BillingCalculator
import com.example.smartbillingsystem1.domain.model.BillSummary
import com.example.smartbillingsystem1.domain.model.CartItem
import com.example.smartbillingsystem1.domain.model.DiscountType
import com.example.smartbillingsystem1.domain.model.OrderWithItems
import com.example.smartbillingsystem1.domain.model.PaymentMethod
import com.example.smartbillingsystem1.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BillingUiState(
    val cartItems: List<CartItem> = emptyList(),
    val overallDiscountType: DiscountType = DiscountType.FLAT_AMOUNT,
    val overallDiscountValue: Double = 0.0,
    val billSummary: BillSummary = BillingCalculator.calculateBill(emptyList()),
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val amountTendered: Double = 0.0,
    val amountTenderedInput: String = "",
    val changeDue: Double = 0.0,
    val splitCashInput: String = "",
    val splitUpiInput: String = "",
    val transactionRef: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val isCartSheetOpen: Boolean = false,
    val itemDiscountTarget: CartItem? = null,
    val isOverallDiscountDialogOpen: Boolean = false,
    val isProcessingPayment: Boolean = false,
    val checkoutCompletedOrderId: Long? = null,
    val completedOrderWithItems: OrderWithItems? = null,
    val errorMessage: String? = null,
    val nextInvoiceNumber: String = "INV-20260822-0001"
)

class BillingViewModel(
    private val billingRepository: BillingRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    private val _overallDiscountType = MutableStateFlow(DiscountType.FLAT_AMOUNT)
    private val _overallDiscountValue = MutableStateFlow(0.0)
    private val _paymentMethod = MutableStateFlow(PaymentMethod.CASH)
    private val _amountTenderedInput = MutableStateFlow("")
    private val _splitCashInput = MutableStateFlow("")
    private val _splitUpiInput = MutableStateFlow("")
    private val _transactionRef = MutableStateFlow("")
    private val _customerName = MutableStateFlow("")
    private val _customerPhone = MutableStateFlow("")
    private val _isCartSheetOpen = MutableStateFlow(false)
    private val _itemDiscountTarget = MutableStateFlow<CartItem?>(null)
    private val _isOverallDiscountDialogOpen = MutableStateFlow(false)
    private val _isProcessingPayment = MutableStateFlow(false)
    private val _checkoutCompletedOrderId = MutableStateFlow<Long?>(null)
    private val _completedOrderWithItems = MutableStateFlow<OrderWithItems?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _nextInvoiceNumber = MutableStateFlow("INV-20260822-0001")

    init {
        refreshInvoiceNumber()
    }

    fun refreshInvoiceNumber() {
        viewModelScope.launch {
            _nextInvoiceNumber.value = billingRepository.getNextInvoiceNumber()
        }
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<BillingUiState> = combine(
        _cartItems,
        _overallDiscountType,
        _overallDiscountValue,
        _paymentMethod,
        _amountTenderedInput,
        _splitCashInput,
        _splitUpiInput,
        _transactionRef,
        _isCartSheetOpen,
        _itemDiscountTarget,
        _isOverallDiscountDialogOpen,
        _isProcessingPayment,
        _checkoutCompletedOrderId,
        _completedOrderWithItems,
        _errorMessage,
        _nextInvoiceNumber
    ) { args: Array<Any?> ->
        val items = args[0] as List<CartItem>
        val discType = args[1] as DiscountType
        val discVal = args[2] as Double
        val payMethod = args[3] as PaymentMethod
        val tenderedStr = args[4] as String
        val splitCashStr = args[5] as String
        val splitUpiStr = args[6] as String
        val txRef = args[7] as String
        val isSheetOpen = args[8] as Boolean
        val targetItem = args[9] as CartItem?
        val isOverallOpen = args[10] as Boolean
        val isProcessing = args[11] as Boolean
        val orderId = args[12] as Long?
        val orderWithItems = args[13] as OrderWithItems?
        val error = args[14] as String?
        val nextInv = args[15] as String

        val summary = BillingCalculator.calculateBill(
            cartItems = items,
            overallDiscountType = discType,
            overallDiscountValue = discVal
        )

        val tenderedAmount = tenderedStr.toDoubleOrNull() ?: summary.finalPayable
        val changeDue = BillingCalculator.calculateChangeDue(summary.finalPayable, tenderedAmount)

        BillingUiState(
            cartItems = items,
            overallDiscountType = discType,
            overallDiscountValue = discVal,
            billSummary = summary,
            paymentMethod = payMethod,
            amountTendered = tenderedAmount,
            amountTenderedInput = tenderedStr,
            changeDue = changeDue,
            splitCashInput = splitCashStr,
            splitUpiInput = splitUpiStr,
            transactionRef = txRef,
            customerName = _customerName.value,
            customerPhone = _customerPhone.value,
            isCartSheetOpen = isSheetOpen,
            itemDiscountTarget = targetItem,
            isOverallDiscountDialogOpen = isOverallOpen,
            isProcessingPayment = isProcessing,
            checkoutCompletedOrderId = orderId,
            completedOrderWithItems = orderWithItems,
            errorMessage = error,
            nextInvoiceNumber = nextInv
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BillingUiState()
    )

    fun addToCart(product: Product) {
        if (product.stockQuantity <= 0) {
            _errorMessage.value = "Cannot add out of stock product: ${product.name}"
            return
        }

        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.product.id == product.id }

        if (existingIndex >= 0) {
            val existing = currentList[existingIndex]
            if (existing.quantity < product.stockQuantity) {
                currentList[existingIndex] = existing.withIncrementedQty(product.stockQuantity)
                _cartItems.value = currentList
            } else {
                _errorMessage.value = "Maximum stock reached for ${product.name} (${product.stockQuantity} available)"
            }
        } else {
            currentList.add(CartItem(product = product, quantity = 1))
            _cartItems.value = currentList
        }
    }

    fun incrementCartItem(productId: Long) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            val item = currentList[index]
            if (item.quantity < item.product.stockQuantity) {
                currentList[index] = item.withIncrementedQty(item.product.stockQuantity)
                _cartItems.value = currentList
            } else {
                _errorMessage.value = "Only ${item.product.stockQuantity} units in stock"
            }
        }
    }

    fun decrementCartItem(productId: Long) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            val item = currentList[index]
            val decremented = item.withDecrementedQty()
            if (decremented != null) {
                currentList[index] = decremented
            } else {
                currentList.removeAt(index)
            }
            _cartItems.value = currentList
        }
    }

    fun removeFromCart(productId: Long) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _overallDiscountValue.value = 0.0
        _amountTenderedInput.value = ""
        _splitCashInput.value = ""
        _splitUpiInput.value = ""
        _transactionRef.value = ""
        _customerName.value = ""
        _customerPhone.value = ""
        _checkoutCompletedOrderId.value = null
        _completedOrderWithItems.value = null
        _errorMessage.value = null
        refreshInvoiceNumber()
    }

    fun setCartSheetOpen(isOpen: Boolean) {
        _isCartSheetOpen.value = isOpen
    }

    fun openItemDiscountDialog(item: CartItem) {
        _itemDiscountTarget.value = item
    }

    fun closeItemDiscountDialog() {
        _itemDiscountTarget.value = null
    }

    fun setItemDiscount(productId: Long, discountType: DiscountType, discountValue: Double) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            currentList[index] = currentList[index].copy(
                discountType = discountType,
                discountValue = discountValue
            )
            _cartItems.value = currentList
        }
        closeItemDiscountDialog()
    }

    fun openOverallDiscountDialog() {
        _isOverallDiscountDialogOpen.value = true
    }

    fun closeOverallDiscountDialog() {
        _isOverallDiscountDialogOpen.value = false
    }

    fun setOverallDiscount(discountType: DiscountType, discountValue: Double) {
        _overallDiscountType.value = discountType
        _overallDiscountValue.value = discountValue
        closeOverallDiscountDialog()
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _paymentMethod.value = method
        _errorMessage.value = null
    }

    fun setAmountTenderedInput(input: String) {
        _amountTenderedInput.value = input
    }

    fun setQuickTenderAmount(amount: Double) {
        _amountTenderedInput.value = if (amount % 1.0 == 0.0) amount.toInt().toString() else amount.toString()
    }

    fun setSplitCashInput(input: String) {
        _splitCashInput.value = input
    }

    fun setSplitUpiInput(input: String) {
        _splitUpiInput.value = input
    }

    fun setTransactionRef(ref: String) {
        _transactionRef.value = ref
    }

    fun setCustomerDetails(name: String, phone: String) {
        _customerName.value = name
        _customerPhone.value = phone
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun completeCheckout(onSuccess: (Long) -> Unit) {
        val currentState = uiState.value
        val summary = currentState.billSummary

        if (summary.items.isEmpty()) {
            _errorMessage.value = "Cart is empty"
            return
        }

        // Validate payment
        var cashAmount = 0.0
        var upiAmount = 0.0
        var tendered = 0.0
        var changeDue = 0.0

        when (currentState.paymentMethod) {
            PaymentMethod.CASH -> {
                tendered = currentState.amountTenderedInput.toDoubleOrNull() ?: summary.finalPayable
                if (tendered < summary.finalPayable) {
                    _errorMessage.value = "Tendered cash (₹$tendered) is less than total payable (₹${summary.finalPayable})"
                    return
                }
                cashAmount = summary.finalPayable
                changeDue = tendered - summary.finalPayable
            }
            PaymentMethod.CARD -> {
                tendered = summary.finalPayable
            }
            PaymentMethod.UPI -> {
                upiAmount = summary.finalPayable
                tendered = summary.finalPayable
            }
            PaymentMethod.SPLIT -> {
                val cash = currentState.splitCashInput.toDoubleOrNull() ?: 0.0
                val upi = currentState.splitUpiInput.toDoubleOrNull() ?: 0.0
                val totalSplit = cash + upi
                if (kotlin.math.abs(totalSplit - summary.finalPayable) > 1.0) {
                    _errorMessage.value = "Split sum (₹$totalSplit) must equal total payable (₹${summary.finalPayable})"
                    return
                }
                cashAmount = cash
                upiAmount = upi
                tendered = totalSplit
            }
        }

        viewModelScope.launch {
            _isProcessingPayment.value = true
            try {
                val orderId = billingRepository.completeSale(
                    billSummary = summary,
                    paymentMethod = currentState.paymentMethod,
                    amountTendered = tendered,
                    changeDue = changeDue,
                    cashAmount = cashAmount,
                    upiAmount = upiAmount,
                    transactionRef = currentState.transactionRef.trim(),
                    customerName = currentState.customerName.trim(),
                    customerPhone = currentState.customerPhone.trim()
                )

                val orderWithItems = billingRepository.getOrderWithItemsByIdDirect(orderId)
                _checkoutCompletedOrderId.value = orderId
                _completedOrderWithItems.value = orderWithItems
                _isProcessingPayment.value = false
                _cartItems.value = emptyList() // clear cart
                onSuccess(orderId)
            } catch (e: Exception) {
                _isProcessingPayment.value = false
                _errorMessage.value = "Checkout failed: ${e.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    fun loadReceipt(orderId: Long) {
        viewModelScope.launch {
            val order = billingRepository.getOrderWithItemsByIdDirect(orderId)
            _completedOrderWithItems.value = order
        }
    }
}
