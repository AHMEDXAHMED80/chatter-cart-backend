package dev.ahmed.nanoerp.service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.mockito.Mockito.mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import dev.ahmed.nanoerp.repository.StoreRepository;
import dev.ahmed.nanoerp.repository.UserRepository;
import dev.ahmed.nanoerp.dto.StoreRequest;
import dev.ahmed.nanoerp.model.Store;

class StoreServiceTest {
	@Mock
	private StoreRepository storeRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private dev.ahmed.nanoerp.mapper.StoreMapper storeMapper;

	@InjectMocks
	private StoreService storeService;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
			// Mock Authentication and SecurityContext for getCurrentUser()
			Authentication authentication = mock(Authentication.class);
			when(authentication.isAuthenticated()).thenReturn(true);
			when(authentication.getPrincipal()).thenReturn(1L);
			when(authentication.getName()).thenReturn("1"); // Return user ID as string
			SecurityContext securityContext = mock(SecurityContext.class);
			when(securityContext.getAuthentication()).thenReturn(authentication);
			SecurityContextHolder.setContext(securityContext);

			// Mock User for getCurrentUser()
			dev.ahmed.nanoerp.model.User mockUser = new dev.ahmed.nanoerp.model.User();
			mockUser.setId(1L);
			mockUser.setFullName("Test User");
			mockUser.setEmail("test@example.com");
			when(userRepository.findById(1L)).thenReturn(java.util.Optional.of(mockUser));
	}

	// Add your test methods here
	@Test
	void testSaveStore() {
		Store store = new Store();
		store.setId(11L);
		store.setName("test");

		when(storeRepository.save(any(Store.class))).thenReturn(store);

		// Mock existsByName to return false (name doesn't exist)
		when(storeRepository.existsByName("test")).thenReturn(false);

		// Create a StoreRequest object and set its properties
		StoreRequest storeRequest = new StoreRequest();
		storeRequest.setName("test");
		storeRequest.setCategory(Store.Category.valueOf("ELECTRONICS")); // Set valid category

		dev.ahmed.nanoerp.dto.StoreResponse result = storeService.createStore(storeRequest);

		assertNotNull(result);
		assertEquals("test", result.getName());
	}
}
