package com.freezedance.app.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Tip(val details: ProductDetails) {
    val title: String get() = details.name
    val price: String get() = details.oneTimePurchaseOfferDetails?.formattedPrice ?: ""
}

sealed interface TipJarState {
    data object Loading : TipJarState
    /** Billing isn't available: not installed from Google Play, or products not set up yet. */
    data object Unavailable : TipJarState
    data class Ready(val tips: List<Tip>, val thanked: Boolean = false) : TipJarState
}

/**
 * "Tip the developer" using Google Play Billing. Each tip is a consumable in-app product
 * created in the Play Console with one of [PRODUCT_IDS]. Tips are consumed right after purchase
 * so they can be bought again.
 */
class TipJar(context: Context) : PurchasesUpdatedListener {

    companion object {
        val PRODUCT_IDS = listOf("tip_small", "tip_medium", "tip_large")
    }

    private val _state = MutableStateFlow<TipJarState>(TipJarState.Loading)
    val state: StateFlow<TipJarState> = _state.asStateFlow()

    private val client = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    fun connect() {
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    loadProducts()
                    consumeLeftoverPurchases()
                } else {
                    _state.value = TipJarState.Unavailable
                }
            }

            override fun onBillingServiceDisconnected() {
                if (_state.value !is TipJarState.Ready) _state.value = TipJarState.Unavailable
            }
        })
    }

    fun disconnect() = client.endConnection()

    fun buy(activity: Activity, tip: Tip) {
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(tip.details).build())
            )
            .build()
        client.launchBillingFlow(activity, params)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            purchases?.forEach { consume(it, thank = true) }
        }
    }

    private fun loadProducts() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                PRODUCT_IDS.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                }
            )
            .build()
        client.queryProductDetailsAsync(params) { result, queryResult ->
            val tips = queryResult.productDetailsList
                .sortedBy { it.oneTimePurchaseOfferDetails?.priceAmountMicros ?: Long.MAX_VALUE }
                .map(::Tip)
            _state.value = if (result.responseCode == BillingClient.BillingResponseCode.OK && tips.isNotEmpty()) {
                TipJarState.Ready(tips)
            } else {
                TipJarState.Unavailable
            }
        }
    }

    /** Finishes tips that were paid but not consumed (e.g. the app closed mid-purchase). */
    private fun consumeLeftoverPurchases() {
        val params = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        client.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                purchases.forEach { consume(it, thank = false) }
            }
        }
    }

    private fun consume(purchase: Purchase, thank: Boolean) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        val params = ConsumeParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
        client.consumeAsync(params) { result, _ ->
            val current = _state.value
            if (thank && result.responseCode == BillingClient.BillingResponseCode.OK && current is TipJarState.Ready) {
                _state.value = current.copy(thanked = true)
            }
        }
    }
}
