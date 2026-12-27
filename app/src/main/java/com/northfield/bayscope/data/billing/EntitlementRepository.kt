package com.northfield.bayscope.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.bayscope.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch



interface EntitlementRepository {
    val entitlementState: StateFlow<EntitlementState>
    fun startConnection()
    fun refreshPurchases()
    fun restorePurchases()
    fun launchPurchase(activity: Activity, plan: PlanOption)
    fun setDebugProPreview(enabled: Boolean)
}

/**
 * Pure-state Play Billing v8 (8.0.0) repository with ON_RESUME reconciliation,
 * pending-purchase safety, and Debug/Test Pro Preview switch.
 */
class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: UserPreferencesRepository,
) : EntitlementRepository, PurchasesUpdatedListener, BillingClientStateListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _entitlementState = MutableStateFlow(EntitlementState())
    override val entitlementState: StateFlow<EntitlementState> = _entitlementState.asStateFlow()

    private var storeProActive: Boolean = false
    private var activeStoreProductId: String? = null
    private var pendingPurchaseDetected: Boolean = false
    private var debugPreviewEnabled: Boolean = false

    private val cachedProducts = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    init {
        scope.launch {
            val snapshot = preferencesRepository.getSnapshot()
            debugPreviewEnabled = snapshot.debugProPreview
            recomputeEntitlement("Free Tier active — offline OBD-II & visual wear tools ready.")
        }
    }

    override fun startConnection() {
        if (!billingClient.isReady) {
            runCatching { billingClient.startConnection(this) }
                .onFailure {
                    _entitlementState.update { state ->
                        state.copy(
                            isBillingLive = false,
                            statusMessage = "Play Store unavailable offline; use Debug Pro Preview to test Pro.",
                        )
                    }
                }
        } else {
            refreshPurchases()
        }
    }

    override fun onBillingSetupFinished(billingResult: BillingResult) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            _entitlementState.update { it.copy(isBillingLive = true) }
            queryCatalogProducts()
            refreshPurchases()
        } else {
            _entitlementState.update {
                it.copy(
                    isBillingLive = false,
                    statusMessage = "Play Billing unavailable (${billingResult.responseCode}).",
                )
            }
        }
    }

    override fun onBillingServiceDisconnected() {
        _entitlementState.update { it.copy(isBillingLive = false) }
    }

    override fun refreshPurchases() {
        if (!billingClient.isReady) return
        queryOwnedByType(BillingClient.ProductType.SUBS) { subsResult ->
            queryOwnedByType(BillingClient.ProductType.INAPP) { inAppResult ->
                processPurchases(subsResult + inAppResult)
            }
        }
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            _entitlementState.update {
                it.copy(statusMessage = "Connecting to Google Play to restore purchases...")
            }
            return
        }
        refreshPurchases()
    }

    override fun launchPurchase(activity: Activity, plan: PlanOption) {
        if (!billingClient.isReady) {
            startConnection()
            _entitlementState.update {
                it.copy(
                    statusMessage = "Play Store billing service is unavailable here. " +
                        "Check network/Play Store or toggle Debug Pro Preview below.",
                )
            }
            return
        }
        val details = cachedProducts[plan.productId]
        if (details == null) {
            queryCatalogProducts()
            _entitlementState.update {
                it.copy(statusMessage = "Catalog syncing with Google Play — please retry in a moment.")
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (plan == PlanOption.LIFETIME) {
            details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken?.let { token ->
                productParamsBuilder.setOfferToken(token)
            }
        } else {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _entitlementState.update {
                it.copy(statusMessage = "Checkout could not start: ${result.debugMessage}")
            }
        }
    }

    override fun setDebugProPreview(enabled: Boolean) {
        debugPreviewEnabled = enabled
        scope.launch {
            preferencesRepository.setDebugProPreview(enabled)
        }
        val msg = if (enabled) {
            "Debug Pro Preview enabled — testing full Pro features locally."
        } else {
            "Debug Pro Preview disabled."
        }
        recomputeEntitlement(msg)
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    processPurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _entitlementState.update {
                    it.copy(statusMessage = "Purchase canceled — no charge made.")
                }
            }
            else -> {
                _entitlementState.update {
                    val code = billingResult.responseCode
                    it.copy(statusMessage = "Billing update ($code): ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun queryCatalogProducts() {
        val subsProducts = listOf(PlanOption.MONTHLY, PlanOption.YEARLY).map { plan ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(plan.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inAppProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PlanOption.LIFETIME.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsProducts).build(),
        ) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { pd ->
                    cachedProducts[pd.productId] = pd
                }
                refreshProductUiList()
            }
        }

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build(),
        ) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { pd ->
                    cachedProducts[pd.productId] = pd
                }
                refreshProductUiList()
            }
        }
    }

    private fun refreshProductUiList() {
        val updated = PlanOption.entries.map { option ->
            val details = cachedProducts[option.productId]
            val price = when {
                details == null -> option.fallbackPrice
                option == PlanOption.LIFETIME ->
                    details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice ?: option.fallbackPrice
                else ->
                    details.subscriptionOfferDetails?.firstOrNull()
                        ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice ?: option.fallbackPrice
            }
            BillingProductUi(
                option = option,
                formattedPrice = price,
                isAvailableFromStore = details != null,
            )
        }
        _entitlementState.update { it.copy(products = updated) }
    }

    private fun queryOwnedByType(
        productType: String,
        onComplete: (List<Purchase>) -> Unit,
    ) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(productType)
            .build()
        billingClient.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                onComplete(purchases)
            } else {
                onComplete(emptyList())
            }
        }
    }

    private fun processPurchases(purchases: List<Purchase>) {
        var foundPurchased = false
        var foundProductId: String? = null
        var foundPending = false

        val validIds = PlanOption.entries.map { it.productId }.toSet()
        purchases.filter { p -> p.products.any { it in validIds } }.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    foundPurchased = true
                    foundProductId = purchase.products.firstOrNull { it in validIds }
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { /* acknowledged */ }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    foundPending = true
                }
                else -> Unit
            }
        }

        storeProActive = foundPurchased
        activeStoreProductId = foundProductId
        pendingPurchaseDetected = foundPending

        val message = when {
            foundPurchased -> "BayScope Pro unlocked via Google Play."
            foundPending -> "Payment pending confirmation from Google Play — Pro unlocks once settled."
            debugPreviewEnabled -> "Debug Pro Preview active."
            else -> "Free Tier active — offline OBD-II & visual wear tools ready."
        }
        recomputeEntitlement(message)
    }

    private fun recomputeEntitlement(statusMessage: String) {
        val effectivePro = storeProActive || debugPreviewEnabled
        _entitlementState.update { state ->
            state.copy(
                tier = if (effectivePro) AppTier.PRO else AppTier.FREE,
                activeProductId = activeStoreProductId ?: if (debugPreviewEnabled) "debug_preview" else null,
                isPendingPurchase = pendingPurchaseDetected,
                isDebugPreview = debugPreviewEnabled,
                statusMessage = statusMessage,
            )
        }
    }
}
