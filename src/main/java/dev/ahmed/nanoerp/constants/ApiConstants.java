package dev.ahmed.nanoerp.constants;
/**
 * Contains all API endpoint constants used throughout the application.
 * This centralized approach makes it easier to maintain and update API routes.
 */
public final class ApiConstants {

    private ApiConstants() {
        throw new UnsupportedOperationException("Utility class");
    }

    // Base API paths
    public static final String AUTH_BASE = "Auth";
    public static final String API_BASE = "api";

    // Auth endpoints
    public static final String AUTH_REGISTER = "Register";
    public static final String AUTH_LOGIN = "Login";
    public static final String AUTH_REFRESH = "refresh";

    // Store endpoints
    public static final String STORE_BASE = "api/store";
    public static final String STORE_CREATE = "create";
    public static final String STORE_LIST = "Stores";
    public static final String STORE_EDIT = "edit/{id}";
    public static final String STORE_DELETE = "delete/{id}";

    // Product endpoints
    public static final String PRODUCT_BASE = "api/product";
    public static final String PRODUCT_LIST = "{storeId}/products";
    public static final String PRODUCT_CREATE = "{storeId}/create";
    public static final String PRODUCT_EDIT = "{storeId}/edit/{productId}";
    public static final String PRODUCT_DELETE = "{storeId}/delete/{productId}";

    // Cart endpoints
    public static final String CART_BASE = "api/cart";
    public static final String CART_VIEW = "view";
    public static final String CART_ADD_ITEM = "{cartId}/add";
    public static final String CART_REMOVE_ITEM = "{cartId}/remove/{cartItemId}";
    public static final String CART_UPDATE_ITEM = "{cartId}/update/{cartItemId}";
    public static final String CART_ITEM_TOTAL = "{cartId}/total/{cartItemsId}";
    public static final String CART_CLEAR = "clear";

    // Order endpoints
    public static final String ORDER_BASE = "api/order";
    public static final String ORDER_CREATE = "create";
    public static final String ORDER_BUYER_LIST = "buyer";
    public static final String ORDER_SELLER_STORE_LIST = "seller/store/{storeId}";
    public static final String ORDER_ITEMS = "{orderId}/items";
    public static final String ORDER_UPDATE_STATUS = "{orderId}/status";
    public static final String ORDER_CANCEL = "{orderId}/cancel";
    public static final String ORDER_VIEW = "{orderId}/order";

    // Stripe endpoints
    public static final String STRIPE_BASE = "api/stripe";
    public static final String STRIPE_WEBHOOK = "webhook";
}
