package dev.ahmed.nanoerp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import dev.ahmed.nanoerp.dto.ProductRequest;
import dev.ahmed.nanoerp.dto.ProductResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.model.Product;
import dev.ahmed.nanoerp.model.Store;
import dev.ahmed.nanoerp.repository.ProductsRepository;
import dev.ahmed.nanoerp.repository.StoreRepository;
import dev.ahmed.nanoerp.model.User;

class ProductsServiceTest {
    @Mock
    private ProductsRepository productsRepository;
    @Mock
    private StoreRepository storeRepository;
    @Mock
    private StoreService storeService;

    @InjectMocks
    private ProductsService productsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetProduct_found() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
            // Set category to avoid NullPointerException
            Product.Category category = Product.Category.valueOf("ELECTRONICS");
            product.setCategory(category);
        when(productsRepository.findById(1L)).thenReturn(Optional.of(product));
        ProductResponse response = productsService.getProduct(1L);
        assertNotNull(response);
        assertEquals("Test Product", response.getName());
    }

    @Test
    void testGetProduct_notFound() {
        when(productsRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(DomainException.class, () -> productsService.getProduct(2L));
    }

    @Test
    void testGetAllProducts_returnsList() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
            // Set category to avoid NullPointerException
            Product.Category category = Product.Category.valueOf("ELECTRONICS");
            product.setCategory(category);
    when(productsRepository.findAllProductsWithImgsByStoreIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(product));
        List<ProductResponse> responses = productsService.getAllProducts(1L);
        assertEquals(1, responses.size());
        assertEquals("Test Product", responses.get(0).getName());
    }
    @Test
    void testCreateProduct_success() {
        Store store = mock(Store.class);
        User owner = mock(User.class);
        when(store.getOwner()).thenReturn(owner);
        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));
        when(storeService.getCurrentUser()).thenReturn(owner);
        ProductRequest req = new ProductRequest();
        req.setSku("SKU1");
        req.setName("New Product");
        req.setSlug("new-product");
        req.setDescription("desc");
        req.setShortDescription("short");
        req.setPrice(BigDecimal.valueOf(10));
        req.setCost(BigDecimal.valueOf(5));
        req.setCategory(Product.Category.ELECTRONICS);
        req.setStatus(Product.Status.DRAFT);
        req.setWeight(BigDecimal.valueOf(1));
        req.setLength(BigDecimal.valueOf(2));
        req.setWidth(BigDecimal.valueOf(3));
        req.setHeight(BigDecimal.valueOf(4));
        // Images left empty for now
        when(productsRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductResponse resp = productsService.createProduct(req, 1L);
        assertNotNull(resp);
        assertEquals("New Product", resp.getName());
    }

    @Test
    void testCreateProduct_unauthorized() {
        Store store = mock(Store.class);
        User owner = mock(User.class);
        when(store.getOwner()).thenReturn(owner);
        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));
        // Simulate unauthorized by returning a different User
        User notOwner = mock(User.class);
        when(storeService.getCurrentUser()).thenReturn(notOwner);
        ProductRequest req = new ProductRequest();
        req.setSku("SKU1");
        req.setName("New Product");
        req.setCategory(Product.Category.ELECTRONICS);
        req.setStatus(Product.Status.DRAFT);
        req.setPrice(BigDecimal.ONE);
        req.setCost(BigDecimal.ONE);
        req.setWeight(BigDecimal.ONE);
        req.setLength(BigDecimal.ONE);
        req.setWidth(BigDecimal.ONE);
        req.setHeight(BigDecimal.ONE);
        assertThrows(DomainException.class, () -> productsService.createProduct(req, 1L));
    }

    @Test
    void testEditProduct_success() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Old Name");
        // Set category to avoid NullPointerException
        Store store = mock(Store.class);
        User owner = mock(User.class);
        when(store.getOwner()).thenReturn(owner);
        when(productsRepository.findById(1L)).thenReturn(Optional.of(product));
        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));
        when(storeService.getCurrentUser()).thenReturn(owner);
        when(storeService.getCurrentUser()).thenReturn(owner);
        ProductRequest req = new ProductRequest();
        req.setName("Updated Name");
        when(productsRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductResponse resp = productsService.editProduct(1L, 1L, req);
        assertNotNull(resp);
        assertEquals("Updated Name", resp.getName());
    }

    @Test
    void testEditProduct_unauthorized() {
        Product product = new Product();
        // Set category to avoid NullPointerException
        Store store = mock(Store.class);
        User owner = mock(User.class);
        when(store.getOwner()).thenReturn(owner);
        when(productsRepository.findById(1L)).thenReturn(Optional.of(product));
        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));
        // Simulate unauthorized by returning a different User
        User notOwner = mock(User.class);
        when(storeService.getCurrentUser()).thenReturn(notOwner);
        when(storeService.getCurrentUser()).thenReturn(notOwner);
        ProductRequest req = new ProductRequest();
        req.setName("Updated Name");
        assertThrows(DomainException.class, () -> productsService.editProduct(1L, 1L, req));
    }
}
