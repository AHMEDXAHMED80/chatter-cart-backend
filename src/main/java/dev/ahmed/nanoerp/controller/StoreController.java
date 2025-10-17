package dev.ahmed.nanoerp.controller;

import static dev.ahmed.nanoerp.constants.ApiConstants.*;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import dev.ahmed.nanoerp.dto.StoreRequest;
import dev.ahmed.nanoerp.dto.StoreResponse;
import dev.ahmed.nanoerp.model.Store;
import dev.ahmed.nanoerp.service.StoreService;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;




@RestController
@RequestMapping(STORE_BASE)
public class StoreController {

private final StoreService storeServices;

public StoreController(StoreService storeServices){
    this.storeServices = storeServices;
}


@PostMapping(STORE_CREATE)
public ResponseEntity<StoreResponse> createStore(@Valid @RequestBody StoreRequest request) {
    StoreResponse store = storeServices.createStore(request);
    return ResponseEntity.ok(store);
}

@GetMapping(STORE_LIST)
public List<StoreResponse> getAllStores() {
    return storeServices.getAllStoreForOwner();
    }
@PatchMapping(STORE_EDIT)
public ResponseEntity<StoreResponse> editStore(@Valid @PathVariable("id") Long storeId, @RequestBody StoreRequest request){
    StoreResponse store =  storeServices.editStore(request, storeId);
    return ResponseEntity.ok(store);
}

@DeleteMapping(STORE_DELETE)
public ResponseEntity<Store> deleteStore(@PathVariable("id") Long storeId){
    storeServices.deleteStore(storeId);
    return ResponseEntity.noContent().build();
}

}

