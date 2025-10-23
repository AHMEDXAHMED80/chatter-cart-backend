package dev.ahmed.nanoerp.service;

import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import dev.ahmed.nanoerp.dto.StoreRequest;
import dev.ahmed.nanoerp.dto.StoreResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.mapper.StoreMapper;
import dev.ahmed.nanoerp.repository.StoreRepository;
import dev.ahmed.nanoerp.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import dev.ahmed.nanoerp.model.Store;
import dev.ahmed.nanoerp.model.User;

import java.util.List;

@Service
public class StoreService {
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;

    public StoreService(StoreRepository storeRepository, UserRepository userRepository) {
        this.storeRepository = storeRepository;
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw DomainException.unauthorized("User is not authenticated");
        }

        Object principal = authentication.getPrincipal();
        Long userId = null;
        if (principal instanceof User userPrincipal) {
            userId = userPrincipal.getId();
        } else if (principal instanceof Long id) {
            userId = id;
        } else if (principal != null) {
            try {
                userId = Long.parseLong(principal.toString());
            } catch (NumberFormatException ignored) {
                // Fall through to try authentication name below
            }
        }

        if (userId == null) {
            String name = authentication.getName();
            if (name == null) {
                throw DomainException.unauthorized("User is not authenticated");
            }
            try {
                userId = Long.parseLong(name);
            } catch (NumberFormatException e) {
                throw DomainException.unauthorized("User is not authenticated");
            }
        }

        return userRepository.findById(userId)
            .orElseThrow(() -> DomainException.notFound("User not found"));
    }

    public StoreResponse createStore(StoreRequest request) {
        boolean isExisted = storeRepository.existsByName(request.getName());
        if (isExisted) {
            throw dev.ahmed.nanoerp.exception.DomainException.conflict("Store name is already used.");
        }
        User currentUser = getCurrentUser();
        Store store = new Store();
        store.setName(request.getName());
        store.setContactEmail(request.getContactEmail());
        store.setPhone(request.getPhone());
        store.setAddress(request.getAddress());
        store.setOwner(currentUser);
        store.setDescription(request.getDescription());
        store.setCategory(request.getCategory());
        if (request.getLogo() != null) {
            store.setLogo(request.getLogo());
        } else {
            // Set empty byte array as default logo
            store.setLogo(new byte[0]);
        }
        
        storeRepository.save(store);

        return StoreMapper.toResponse(store);
    }

    private User requireCurrentUser(){
        User u = getCurrentUser();
        if (u == null) {
            throw DomainException.notFound("Store Not found");
        }
        return u;
    }

    public StoreResponse editStore(StoreRequest request, Long storeId) {
    User currentUser = getCurrentUser();
    Store store = storeRepository.findByStoreIdAndOwnerId(storeId, currentUser.getId())
        .orElseThrow(() -> DomainException.forbidden("Store not found or access denied"));
        
        if (request.getName() != null) {
            if (!store.getName().equals(request.getName()) && storeRepository.existsByName(request.getName())) {
                throw DomainException.conflict("Store name is already used.");
            }
        
            store.setName(request.getName());
        }
        if (request.getContactEmail() != null) {
            store.setContactEmail(request.getContactEmail());
        }
        if (request.getPhone() != null) {
            store.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            store.setAddress(request.getAddress());
        }
        if (request.getDescription() != null) {
            store.setDescription(request.getDescription());
        }
        if (request.getCategory() != null) {
            store.setCategory(request.getCategory());
        }
        if (request.getLogo() != null) {
            store.setLogo(request.getLogo());
        }
        storeRepository.save(store);

        return StoreMapper.toResponse(store);
    }

    @Transactional(readOnly = true)
    public List<StoreResponse> getAllStoreForOwner() {
        User currentUser = requireCurrentUser();
        
        return storeRepository.findStoreByOwnerOrderByCreatedAtDesc(currentUser.getId()).stream()
        .map(StoreMapper::toResponse)
        .toList();
 

    }
    @Transactional
    public void deleteStore(Long storeId){
    User currentUser = getCurrentUser();
    Store store = storeRepository.findByStoreIdAndOwnerId(storeId, currentUser.getId())
        .orElseThrow(() -> DomainException.forbidden("Store not found or access denied"));
    storeRepository.delete(store);

    }

    
}
