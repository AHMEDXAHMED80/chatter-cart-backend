package dev.ahmed.nanoerp.mapper;

import org.springframework.stereotype.Component;
import dev.ahmed.nanoerp.dto.StoreResponse;
import dev.ahmed.nanoerp.model.Store;

@Component
public class StoreMapper {
    public static StoreResponse toResponse(Store s) {
        String ownerName = s.getOwner().getFullName();
        StoreResponse r = new StoreResponse();

        r.setId(s.getId());
        r.setName(s.getName());
        r.setCategory(s.getCategory().name());
        r.setAddress(s.getAddress());              // ← Missing field added
        r.setLogo(s.getLogo());
        r.setContactEmail(s.getContactEmail());
        r.setPhone(s.getPhone());
        r.setDescription(s.getDescription());
        r.setOwnerName(ownerName);
        r.setCreatedAt(s.getCreatedAt());          // ← Missing field added

        return r;
    }
}
