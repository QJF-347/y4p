package org.whoismacy.mainconsumapp.ui.screens.checkout

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.whoismacy.mainconsumapp.data.model.PaymentMethod

/**
 * M-PESA settles through the backend, so the checkout has to give up the tender
 * when the connection drops instead of letting the cashier ring a dead payment.
 */
class CheckoutOfflineFallbackTest {

    @Test
    fun goingOfflineWithMpesaSelectedFallsBackToCash() {
        val state = CheckoutState(
            selectedPaymentMethod = PaymentMethod.MPESA,
            keypadTarget = KeypadTarget.MPESA_PHONE,
            isOnline = true,
        )

        val offline = state.withConnectivity(false)

        assertEquals(PaymentMethod.CASH, offline.selectedPaymentMethod)
        assertEquals(KeypadTarget.CASH_RECEIVED, offline.keypadTarget)
        assertFalse(offline.isOnline)
    }

    @Test
    fun goingOfflineWithSplitSelectedFallsBackToCash() {
        val state = CheckoutState(
            selectedPaymentMethod = PaymentMethod.SPLIT,
            keypadTarget = KeypadTarget.SPLIT_CASH,
        )

        val offline = state.withConnectivity(false)

        assertEquals(PaymentMethod.CASH, offline.selectedPaymentMethod)
        assertEquals(KeypadTarget.CASH_RECEIVED, offline.keypadTarget)
        assertFalse(offline.replaceOnNextKey)
    }

    @Test
    fun goingOfflineOnCashKeepsTheTypedAmount() {
        val state = CheckoutState(
            selectedPaymentMethod = PaymentMethod.CASH,
            amountReceivedText = "1500",
            keypadTarget = KeypadTarget.CASH_RECEIVED,
        )

        val offline = state.withConnectivity(false)

        assertEquals(PaymentMethod.CASH, offline.selectedPaymentMethod)
        assertEquals("1500", offline.amountReceivedText)
        assertFalse(offline.isOnline)
    }

    @Test
    fun comingBackOnlineKeepsTheCashTender() {
        val state = CheckoutState(
            selectedPaymentMethod = PaymentMethod.CASH,
            amountReceivedText = "1500",
            isOnline = false,
        )

        val online = state.withConnectivity(true)

        assertEquals(PaymentMethod.CASH, online.selectedPaymentMethod)
        assertEquals("1500", online.amountReceivedText)
        assertTrue(online.isOnline)
    }

    @Test
    fun anUnchangedConnectionLeavesTheStateAlone() {
        val state = CheckoutState(selectedPaymentMethod = PaymentMethod.MPESA, isOnline = false)

        assertSame(state, state.withConnectivity(false))
    }
}
