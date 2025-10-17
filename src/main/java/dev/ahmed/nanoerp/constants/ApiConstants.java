package dev.ahmed.nanoerp.constants;

/**
 * Contains all API endpoint constants used throughout the application.
 * This centralized approach makes it easier to maintain and update API routes.
 */
public final class ApiConstants {
    
    // Prevent instantiation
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
}
