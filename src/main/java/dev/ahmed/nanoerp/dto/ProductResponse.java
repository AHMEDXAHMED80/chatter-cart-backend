package dev.ahmed.nanoerp.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import dev.ahmed.nanoerp.model.Product;

public class ProductResponse {
	private Long id;
	private String sku;
	private String name;
	private String slug;
	private String shortDescription;
	private String description;
	private BigDecimal price;
	private BigDecimal cost;
	private String category;
	private String status;
	private BigDecimal weight;
	private BigDecimal length;
	private BigDecimal width;
	private BigDecimal height;
	private Integer stockQuantity;
	private Instant createdAt;
	private Instant updatedAt;
	private Long storeId;
	private List<Image> images = new ArrayList<>();

	public static class Image {
		private Long id;
		private int imageIndex;
		private boolean primaryImage;
		private String filename;
		private long sizeBytes;
		private Instant createdAt;
		private Instant updatedAt;
        private byte[] data;
		private Product product;

		public Image() {}

		public Long getId() { return id; }
		public void setId(Long id) { this.id = id; }
		public int getImageIndex() { return imageIndex; }
		public void setImageIndex(int imageIndex) { this.imageIndex = imageIndex; }
		public boolean isPrimaryImage() { return primaryImage; }
		public void setPrimaryImage(boolean primaryImage) { this.primaryImage = primaryImage; }
		public String getFilename() { return filename; }
		public void setFilename(String filename) { this.filename = filename; }
		public long getSizeBytes() { return sizeBytes; }
		public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
		public Instant getCreatedAt() { return createdAt; }
		public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
		public Instant getUpdatedAt() { return updatedAt; }
		public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
		public void setProduct(Product product){this.product=product;}
		public Product getProduct(){return product;}

        public byte[] getData() { return data; }
        public void setData(byte[] data) { this.data = data; }
	}

	public ProductResponse() {}

	// getters / setters
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getSku() { return sku; }
	public void setSku(String sku) { this.sku = sku; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getSlug() { return slug; }
	public void setSlug(String slug) { this.slug = slug; }
	public String getShortDescription() { return shortDescription; }
	public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }
	public BigDecimal getCost() { return cost; }
	public void setCost(BigDecimal cost) { this.cost = cost; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public BigDecimal getWeight() { return weight; }
	public void setWeight(BigDecimal weight) { this.weight = weight; }
	public BigDecimal getLength() { return length; }
	public void setLength(BigDecimal length) { this.length = length; }
	public BigDecimal getWidth() { return width; }
	public void setWidth(BigDecimal width) { this.width = width; }
	public BigDecimal getHeight() { return height; }
	public void setHeight(BigDecimal height) { this.height = height; }
	public Integer getStockQuantity() { return stockQuantity; }
	public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
	public Instant getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
	public Long getStoreId() { return storeId; }
	public void setStoreId(Long storeId) { this.storeId = storeId; }
	public List<Image> getImages() { return images; }
	public void setImages(List<Image> images) { this.images = images; }

}
