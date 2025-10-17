package dev.ahmed.nanoerp.mapper;

import dev.ahmed.nanoerp.dto.ProductResponse;
import dev.ahmed.nanoerp.model.Product;

import java.util.List;

import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ProductMapper {

    public static ProductResponse toResponse(Product p) {
        if (p == null) return null;
        ProductResponse r = new ProductResponse();
        String Category = p.getCategory().name();
        String Status = p.getStatus().name();
        r.setId(p.getId());
        r.setSku(p.getSku());
        r.setName(p.getName());
        r.setSlug(p.getSlug());
        r.setShortDescription(p.getShortDescription());
        r.setDescription(p.getDescription());
        r.setPrice(p.getPrice());
        r.setCost(p.getCost());
        r.setCategory(Category);
        r.setStatus(Status);
        r.setWeight(p.getWeight());
        r.setLength(p.getLength());
        r.setWidth(p.getWidth());
        r.setHeight(p.getHeight());
        r.setStockQuantity(p.getStockQuantity());
        r.setCreatedAt(p.getCreatedAt());
        r.setUpdatedAt(p.getUpdatedAt());
        r.setStoreId(p.getStore() != null ? p.getStore().getId() : null);

        List<ProductResponse.Image> imgs = new ArrayList<>();
        if (p.getImages() != null) {
            imgs = p.getImages().stream()
                .map(img -> {
                    ProductResponse.Image i = new ProductResponse.Image();
                    i.setId(img.getId());
                    i.setImageIndex(img.getImageIndex());
                    i.setPrimaryImage(img.isPrimaryImage());
                    i.setFilename(img.getFilename());
                    i.setSizeBytes(img.getSizeBytes());
                    i.setCreatedAt(img.getCreatedAt());
                    i.setUpdatedAt(img.getUpdatedAt());
                    return i;
                }).toList();
        }

        r.getImages().addAll(imgs);

        return r;
    }

}
