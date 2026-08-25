package yio.tro.onliyoy.lwjgl3;

import yio.tro.onliyoy.IBillingManagerYio;

/** Non-commercial desktop builds do not expose a store or purchase flow. */
public final class DesktopBillingManager implements IBillingManagerYio {

    @Override
    public void launch() {
        // Intentionally unavailable on desktop.
    }

    @Override
    public void finish() {
        // Nothing to close.
    }

    @Override
    public void showPurchaseDialog(String productId) {
        System.out.println("Desktop billing is unavailable: " + productId);
    }

    @Override
    public void onProductConsumed(String token) {
        // No desktop purchases can be consumed.
    }

    @Override
    public void restorePurchases() {
        // No desktop purchases can be restored.
    }

    @Override
    public void launchAndRestorePurchases() {
        // No desktop store is configured.
    }
}
