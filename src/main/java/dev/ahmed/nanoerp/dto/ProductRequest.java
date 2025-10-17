package dev.ahmed.nanoerp.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import dev.ahmed.nanoerp.dto.ProductResponse.Image;
import dev.ahmed.nanoerp.model.Product;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProductRequest {
    @NotNull
    private Integer stockQuantity;
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    @NotBlank
    private String sku;
    @NotBlank
	private String name;
    private String slug;
    @NotBlank
	private String shortDescription;
    private String description;
    @NotNull
	private BigDecimal price;
    private BigDecimal cost;
    @NotNull
	private Product.Category category;
    @NotNull
    private Product.Status status;
    @NotNull
	private BigDecimal weight;
    @NotNull
	private BigDecimal length;
    @NotNull
	private BigDecimal width;
    @NotNull
	private BigDecimal height;
    
    private List<Image> images = new ArrayList<>();

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getShortDescription() { return shortDescription; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }

    public Product.Category getCategory() { return category; }
    public void setCategory(Product.Category category) { this.category = category; }

    public Product.Status getStatus() { return status; }
    public void setStatus(Product.Status status) { this.status = status; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public BigDecimal getLength() { return length; }
    public void setLength(BigDecimal length) { this.length = length; }

    public BigDecimal getWidth() { return width; }
    public void setWidth(BigDecimal width) { this.width = width; }

    public BigDecimal getHeight() { return height; }
    public void setHeight(BigDecimal height) { this.height = height; }

    public List<Image> getImages() { return images; }
    public void setImages(List<Image> images) { this.images = images; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
