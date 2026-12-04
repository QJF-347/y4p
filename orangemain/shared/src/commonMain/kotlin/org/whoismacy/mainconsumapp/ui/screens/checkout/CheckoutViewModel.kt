package org.whoismacy.mainconsumapp.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.whoismacy.mainconsumapp.data.model.CartItem
import org.whoismacy.mainconsumapp.data.model.PaymentMethod
import org.whoismacy.mainconsumapp.data.model.PaymentStatus
import org.whoismacy.mainconsumapp.data.model.Sale
import org.whoismacy.mainconsumapp.data.network.NetworkMonitor
import org.whoismacy.mainconsumapp.data.remote.ApiException
import org.whoismacy.mainconsumapp.data.remote.BackendApi
import org.whoismacy.mainconsumapp.data.repository.CartRepository
import org.whoismacy.mainconsumapp.data.repository.SettingsRepository
import org.whoismacy.mainconsumapp.data.repository.TransactionRepository
import org.whoismacy.mainconsumapp.data.sync.SyncService
import org.whoismacy.mainconsumapp.util.CurrencyFormatter
import org.whoismacy.mainconsumapp.util.UuidV7
import kotlin.math.roundToLong

/** Which field the on-screen keypad is currently editing. */
enum class KeypadTarget {
    CASH_RECEIVED,
    MPESA_PHONE,
    SPLIT_CASH,
    SPLIT_MPESA,
}

data class CheckoutState(
    val totalAmount: Double = 0.0,
    val amountReceivedText: String = "",
    val phoneNumberText: String = "07",
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.CASH,
    /** The one field the single on-screen keypad writes to. */
    val keypadTarget: KeypadTarget = KeypadTarget.CASH_RECEIVED,
    /**
     * Tapping a field means "enter this amount": the next key replaces the
     * derived value already shown there instead of appending to it.
     */
    val replaceOnNextKey: Boolean = false,
    val isProcessing: Boolean = false,
    val paymentStatus: String? = null,
    val paymentError: String? = null,
    val isPaymentComplete: Boolean = false,
    val completedSale: Sale? = null,
    val showReceipt: Boolean = false,
    val cartItems: List<CartItem> = emptyList(),
    /** Cash leg of a SPLIT sale; the other leg is always derived from the total. */
    val splitCashText: String = "",
    /** M-PESA leg of a SPLIT sale; derived when the cashier edits the cash side. */
    val splitMpesaText: String = "",
    /**
     * A SPLIT sale whose M-PESA leg has not settled. The cash is already
     * recorded, so the sale stays PENDING and the prompt can be retried without
     * taking the cash twice.
     */
    val pendingSplitSale: Sale? = null,
    val pendingSplitPhone: String? = null,
    /**
     * M-PESA settles through the backend, so with no internet it is not an
     * option at this till until the connection comes back.
     */
    val isOnline: Boolean = true,
)

class CheckoutViewModel(
    private val backendApi: BackendApi,
    private val syncService: SyncService,
    private val settingsRepository: SettingsRepository,
    private val transactionRepository: TransactionRepository,
    private val cartRepository: CartRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val _state = MutableStateFlow(CheckoutState())
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    init {
        _state.update {
            it.copy(
                cartItems = cartRepository.cartItems.value,
                isOnline = networkMonitor.isOnline.value,
            )
        }
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online -> applyConnectivity(online) }
        }
    }

    /**
     * Losing the connection pulls the tender back to cash, since an M-PESA or
     * split sale cannot be started and an STK prompt would never be answered.
     */
    private fun applyConnectivity(online: Boolean) {
        _state.update { it.withConnectivity(online) }
    }

    /** Called once when the screen opens with the order total. */
    fun initialize(totalAmount: Double) {
        _state.update { it.copy(totalAmount = totalAmount) }
    }

    fun onAmountReceivedChanged(value: String) {
        _state.update { it.copy(amountReceivedText = value, replaceOnNextKey = false, paymentError = null) }
    }

    fun onPhoneNumberChanged(value: String) {
        _state.update { it.copy(phoneNumberText = value, replaceOnNextKey = false, paymentError = null) }
    }

    fun setKeypadTarget(target: KeypadTarget) {
        _state.update {
            if (it.keypadTarget == target) {
                it.copy(paymentError = null)
            } else {
                it.copy(keypadTarget = target, replaceOnNextKey = true, paymentError = null)
            }
        }
    }

    fun setPaymentMethod(method: PaymentMethod) {
        if (method != PaymentMethod.CASH && !networkMonitor.isOnline.value) {
            _state.update { it.copy(paymentError = OFFLINE_MPESA_MESSAGE) }
            return
        }
        // Keep the cash amount and the M-PESA number in separate fields so
        // switching method never overwrites either.
        _state.update {
            it.copy(
                selectedPaymentMethod = method,
                keypadTarget = when (method) {
                    PaymentMethod.CASH -> KeypadTarget.CASH_RECEIVED
                    PaymentMethod.MPESA -> KeypadTarget.MPESA_PHONE
                    PaymentMethod.SPLIT -> KeypadTarget.SPLIT_CASH
                },
                replaceOnNextKey = false,
                paymentError = null,
            )
        }
    }

    /** Edits the cash side of a SPLIT sale; the M-PESA leg becomes the remainder. */
    fun onSplitCashChanged(value: String) {
        _state.update { current ->
            val totalCents = amountCents(current.totalAmount)
            // A blank side means zero, so clearing one leg puts the whole
            // balance back on the other.
            val cashCents = amountCents(value) ?: 0L
            val remainder = (totalCents - cashCents).coerceAtLeast(0L)
            current.copy(
                splitCashText = value,
                splitMpesaText = centsToInputText(remainder),
                keypadTarget = KeypadTarget.SPLIT_CASH,
                replaceOnNextKey = false,
                paymentError = null,
            )
        }
    }

    /** Edits the M-PESA side of a SPLIT sale; the cash leg becomes the remainder. */
    fun onSplitMpesaChanged(value: String) {
        _state.update { current ->
            val totalCents = amountCents(current.totalAmount)
            val mpesaCents = amountCents(value) ?: 0L
            val cash = (totalCents - mpesaCents).coerceAtLeast(0L)
            current.copy(
                splitMpesaText = value,
                splitCashText = centsToInputText(cash),
                keypadTarget = KeypadTarget.SPLIT_MPESA,
                replaceOnNextKey = false,
                paymentError = null,
            )
        }
    }

    /**
     * Records the sale as PENDING, pushes it to the backend, then asks the
     * backend to start the STK push and polls for the server-owned outcome.
     * API_CONTRACT §5: the gateway, not the till, talks to Daraja.
     */
    fun sendStkPush(totalAmount: Double) {
        if (!networkMonitor.isOnline.value) {
            _state.update { it.copy(paymentError = OFFLINE_MPESA_MESSAGE) }
            return
        }
        val phoneNumber = _state.value.phoneNumberText
        val items = cartRepository.cartItems.value
        if (!isPlausibleKenyanMsisdn(phoneNumber)) {
            _state.update { it.copy(paymentError = "Enter a 10-digit M-PESA number, e.g. 0712345678") }
            return
        }

        _state.update { it.copy(isProcessing = true, paymentStatus = "Sending M-PESA request…", paymentError = null) }

        viewModelScope.launch {
            val settings = settingsRepository.current()
            if (settings == null) {
                _state.update { it.copy(
                    isProcessing = false,
                    paymentStatus = null,
                    paymentError = "Set up this till in Device setup before taking M-PESA payments."
                ) }
                return@launch
            }

            val saleId = UuidV7.new()
            val sale = try {
                transactionRepository.completeSale(
                    saleId = saleId,
                    cartItems = items,
                    paymentMethod = PaymentMethod.MPESA,
                    amountReceived = 0.0,
                    cashierName = settings.cashierName,
                    paymentStatus = PaymentStatus.PENDING,
                    deviceTag = settings.deviceId,
                ).also { cartRepository.clearCart() }
            } catch (e: Exception) {
                _state.update { it.copy(isProcessing = false, paymentError = e.message ?: "Could not record the sale") }
                return@launch
            }

            try {
                syncService.pushPending()
                if (!transactionRepository.isSaleSynced(saleId)) {
                    _state.update { it.copy(
                        isProcessing = false,
                        paymentStatus = null,
                        paymentError = "M-PESA needs a connection: the sale was saved as PENDING but not sent. " +
                            "It will sync when connectivity returns."
                    ) }
                    return@launch
                }

                val attempt = backendApi.stkPush(saleId, phoneNumber.trim())
                _state.update { it.copy(paymentStatus = "Check the customer's phone for the M-PESA PIN prompt.") }

                var status = attempt.status
                var receipt: String? = null
                var failureReason: String? = null
                var waitedMs = 0L
                while (status == "PENDING" && waitedMs < POLL_TIMEOUT_MS) {
                    val interval = attempt.pollAfterMs ?: DEFAULT_POLL_MS
                    delay(interval)
                    waitedMs += interval
                    val polled = backendApi.paymentStatus(attempt.paymentTransactionId)
                    status = polled.status
                    receipt = polled.mpesaReceiptNumber
                    failureReason = polled.resultDesc
                }

                when (status) {
                    "SUCCESS" -> {
                        transactionRepository.applyPaymentOutcome(saleId, PaymentStatus.PAID, receipt)
                        _state.update { it.copy(
                            isProcessing = false,
                            paymentStatus = "Payment successful",
                            isPaymentComplete = true,
                            completedSale = sale.copy(
                                paymentStatus = PaymentStatus.PAID,
                                mpesaRef = receipt,
                                synced = true,
                                amountReceived = sale.totalAmount,
                                changeAmount = 0.0,
                            ),
                            showReceipt = true,
                        ) }
                    }
                    "FAILED" -> {
                        transactionRepository.applyPaymentOutcome(saleId, PaymentStatus.FAILED, null)
                        _state.update { it.copy(
                            isProcessing = false,
                            paymentStatus = null,
                            paymentError = "M-PESA payment failed: ${failureReason ?: "customer did not authorise"}",
                        ) }
                    }
                    else -> _state.update { it.copy(
                        isProcessing = false,
                        paymentStatus = "Still waiting for M-PESA confirmation. Check History later.",
                    ) }
                }
            } catch (e: ApiException) {
                _state.update { it.copy(
                    isProcessing = false,
                    paymentStatus = null,
                    paymentError = "${e.message}${if (e.code.isBlank()) "" else " (${e.code})"}. " +
                        "The sale is saved as PENDING.",
                ) }
            } catch (e: Exception) {
                _state.update { it.copy(
                    isProcessing = false,
                    paymentStatus = null,
                    paymentError = "Network error: ${e.message ?: "could not reach the backend"}. " +
                        "The sale is saved as PENDING.",
                ) }
            }
        }
    }

    fun completeCashSale(totalAmount: Double) {
        val amountReceived = _state.value.amountReceivedText.toDoubleOrNull()
        if (amountReceived == null || amountReceived <= 0.0) {
            _state.update { it.copy(paymentError = "Enter how much cash the customer gave you") }
            return
        }
        if (amountReceived < totalAmount) {
            _state.update { it.copy(paymentError = "Cash received is less than the total due") }
            return
        }
        val items = cartRepository.cartItems.value

        _state.update { it.copy(isProcessing = true, paymentError = null) }

        viewModelScope.launch {
            val settings = settingsRepository.current()
            val sale = transactionRepository.completeSale(
                saleId = UuidV7.new(),
                cartItems = items,
                paymentMethod = PaymentMethod.CASH,
                amountReceived = amountReceived,
                cashierName = settings?.cashierName,
                deviceTag = settings?.deviceId,
            )

            cartRepository.clearCart()
            _state.update { it.copy(
                isProcessing = false,
                isPaymentComplete = true,
                completedSale = sale,
                showReceipt = true
            ) }

            // Cash sales stay valid offline; push in the background and let a
            // later sync retry if the network is down.
            runCatching { syncService.pushPending() }
        }
    }

    /**
     * Split tender: take some of the total in cash and charge the remainder to
     * M-PESA. The cash is recorded immediately, so the sale is persisted
     * PENDING and its M-PESA leg can be retried without taking the cash again.
     */
    fun sendSplitSale(totalAmount: Double) {
        if (!networkMonitor.isOnline.value) {
            _state.update { it.copy(paymentError = OFFLINE_MPESA_MESSAGE) }
            return
        }
        val cash = _state.value.splitCashText.toDoubleOrNull() ?: 0.0
        val phone = _state.value.phoneNumberText
        val cashCents = (cash * 100).roundToLong()
        val totalCents = (totalAmount * 100).roundToLong()
        splitShapeError(cashCents, totalCents)?.let { message ->
            _state.update { it.copy(paymentError = message) }
            return
        }
        if (!isPlausibleKenyanMsisdn(phone)) {
            _state.update { it.copy(paymentError = "Enter a 10-digit M-PESA number, e.g. 0712345678") }
            return
        }
        val items = cartRepository.cartItems.value

        _state.update { it.copy(isProcessing = true, paymentStatus = "Recording cash and starting M-PESA…", paymentError = null) }

        viewModelScope.launch {
            val settings = settingsRepository.current()
            if (settings == null) {
                _state.update { it.copy(
                    isProcessing = false,
                    paymentStatus = null,
                    paymentError = "Set up this till in Device setup before taking payments."
                ) }
                return@launch
            }

            val saleId = UuidV7.new()
            val cashAmount = cashCents / 100.0
            val sale = try {
                transactionRepository.completeSale(
                    saleId = saleId,
                    cartItems = items,
                    paymentMethod = PaymentMethod.SPLIT,
                    amountReceived = cashAmount,
                    cashApplied = cashAmount,
                    cashierName = settings.cashierName,
                    paymentStatus = PaymentStatus.PENDING,
                    deviceTag = settings.deviceId,
                ).also { cartRepository.clearCart() }
            } catch (e: Exception) {
                _state.update { it.copy(isProcessing = false, paymentError = e.message ?: "Could not record the sale") }
                return@launch
            }

            runCatching { syncService.pushPending() }
            if (!transactionRepository.isSaleSynced(saleId)) {
                _state.update { it.copy(
                    isProcessing = false,
                    paymentStatus = null,
                    pendingSplitSale = sale,
                    pendingSplitPhone = phone,
                    paymentError = "Cash ${CurrencyFormatter.format(cashAmount)} recorded. M-PESA needs a connection — retry when you're back online.",
                ) }
                return@launch
            }
            runSplitStk(sale, phone)
        }
    }

    /** Restarts just the M-PESA leg of a PENDING split sale; the cash is untouched. */
    fun retrySplitStk() {
        val sale = _state.value.pendingSplitSale ?: return
        if (!networkMonitor.isOnline.value) {
            _state.update { it.copy(paymentError = OFFLINE_MPESA_MESSAGE) }
            return
        }
        val phone = _state.value.pendingSplitPhone ?: _state.value.phoneNumberText
        if (!isPlausibleKenyanMsisdn(phone)) {
            _state.update { it.copy(paymentError = "Enter a 10-digit M-PESA number, e.g. 0712345678") }
            return
        }
        _state.update { it.copy(isProcessing = true, paymentStatus = "Retrying M-PESA…", paymentError = null) }
        viewModelScope.launch {
            runCatching { syncService.pushPending() }
            if (!transactionRepository.isSaleSynced(sale.id)) {
                _state.update { it.copy(
                    isProcessing = false,
                    paymentStatus = null,
                    paymentError = "Still offline: the cash is recorded and the M-PESA leg will start when you're back online.",
                ) }
                return@launch
            }
            runSplitStk(sale, phone)
        }
    }

    private suspend fun runSplitStk(sale: Sale, phone: String) {
        try {
            // A fresh key per attempt: the same key would replay the previous
            // (possibly failed) STK prompt instead of reaching Daraja again.
            val attempt = backendApi.stkPush(
                saleId = sale.id,
                phoneNumber = phone.trim(),
                idempotencyKey = "stk-${sale.id}-${UuidV7.new()}",
            )
            _state.update { it.copy(paymentStatus = "Check the customer's phone for the M-PESA PIN prompt.") }

            var status = attempt.status
            var receipt: String? = null
            var failureReason: String? = null
            var waitedMs = 0L
            while (status == "PENDING" && waitedMs < POLL_TIMEOUT_MS) {
                val interval = attempt.pollAfterMs ?: DEFAULT_POLL_MS
                delay(interval)
                waitedMs += interval
                val polled = backendApi.paymentStatus(attempt.paymentTransactionId)
                status = polled.status
                receipt = polled.mpesaReceiptNumber
                failureReason = polled.resultDesc
            }

            when (status) {
                "SUCCESS" -> {
                    transactionRepository.applyPaymentOutcome(sale.id, PaymentStatus.PAID, receipt)
                    _state.update { it.copy(
                        isProcessing = false,
                        paymentStatus = "Payment successful",
                        isPaymentComplete = true,
                        completedSale = sale.copy(paymentStatus = PaymentStatus.PAID, mpesaRef = receipt, synced = true),
                        showReceipt = true,
                        pendingSplitSale = null,
                        pendingSplitPhone = null,
                    ) }
                }
                "FAILED" -> {
                    // Do not mark the sale FAILED: keep it PENDING so the M-PESA
                    // leg can be retried and the cash already taken stays on record.
                    _state.update { it.copy(
                        isProcessing = false,
                        paymentStatus = null,
                        pendingSplitSale = sale,
                        pendingSplitPhone = phone,
                        paymentError = "M-PESA leg failed: ${failureReason ?: "customer did not authorise"}. " +
                            "Cash ${CurrencyFormatter.format(sale.cashAmount)} is recorded — retry the M-PESA leg or settle it in History.",
                    ) }
                }
                else -> _state.update { it.copy(
                    isProcessing = false,
                    paymentStatus = "M-PESA not confirmed yet. The sale stays pending — retry or check History later.",
                    pendingSplitSale = sale,
                    pendingSplitPhone = phone,
                ) }
            }
        } catch (e: ApiException) {
            val detail = if (e.code == "STK_IN_PROGRESS") {
                "An M-PESA prompt is already in flight for this sale — wait for the customer to respond."
            } else {
                "${e.message}${if (e.code.isBlank()) "" else " (${e.code})"}."
            }
            _state.update { it.copy(
                isProcessing = false,
                paymentStatus = null,
                pendingSplitSale = sale,
                pendingSplitPhone = phone,
                paymentError = "$detail Cash ${CurrencyFormatter.format(sale.cashAmount)} is recorded; the sale stays pending.",
            ) }
        } catch (e: Exception) {
            _state.update { it.copy(
                isProcessing = false,
                paymentStatus = null,
                pendingSplitSale = sale,
                pendingSplitPhone = phone,
                paymentError = "Network error: ${e.message ?: "could not reach the backend"}. " +
                    "Cash ${CurrencyFormatter.format(sale.cashAmount)} is recorded; retry the M-PESA leg when back online.",
            ) }
        }
    }

    private fun splitShapeError(cashCents: Long, totalCents: Long): String? {
        if (cashCents <= 0L) return "Enter the cash the customer is paying (more than zero)"
        if (cashCents >= totalCents) return "Cash covers the whole sale — use the Cash method instead"
        val remainder = totalCents - cashCents
        if (remainder < 100L) return "The M-PESA remainder must be at least KES 1"
        if (remainder % 100L != 0L) return "The M-PESA remainder must be a whole number of shillings — adjust the cash"
        return null
    }

    fun hideReceipt() {
        _state.update { it.copy(showReceipt = false) }
    }

    /** A Kenyan M-PESA number is exactly 10 digits, e.g. 0712345678. */
    private fun isPlausibleKenyanMsisdn(raw: String): Boolean =
        raw.filter { it.isDigit() }.length == MPESA_PHONE_DIGITS

    private companion object {
        const val OFFLINE_MPESA_MESSAGE =
            "No internet connection — M-PESA needs internet. Take cash instead."
        const val MPESA_PHONE_DIGITS = 10
        const val DEFAULT_POLL_MS = 2_000L
        const val POLL_TIMEOUT_MS = 120_000L
    }
}

/** Raw keypad text for an amount, without currency formatting or grouping. */
internal fun amountInputText(amount: Double): String = centsToInputText(amountCents(amount))
/** Whole shillings print without decimals; cents keep two digits. */
internal fun centsToInputText(cents: Long): String {
    val safe = cents.coerceAtLeast(0L)
    val whole = safe / 100
    val frac = safe % 100
    return if (frac == 0L) whole.toString() else "$whole.${frac.toString().padStart(2, '0')}"
}

/**
 * Applies a connectivity change to the checkout: an M-PESA or split tender is
 * impossible without internet, so it drops back to cash. Kept separate from the
 * ViewModel so the fallback rules can be tested without a database.
 */
internal fun CheckoutState.withConnectivity(online: Boolean): CheckoutState = when {
    isOnline == online -> this
    online -> copy(isOnline = true)
    selectedPaymentMethod == PaymentMethod.CASH -> copy(isOnline = false)
    else -> copy(
        isOnline = false,
        selectedPaymentMethod = PaymentMethod.CASH,
        keypadTarget = KeypadTarget.CASH_RECEIVED,
        replaceOnNextKey = false,
    )
}

private fun amountCents(amount: Double): Long = (amount * 100).roundToLong()

private fun amountCents(text: String): Long? = text.toDoubleOrNull()?.let(::amountCents)
