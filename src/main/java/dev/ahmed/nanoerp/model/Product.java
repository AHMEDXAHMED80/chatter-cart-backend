package dev.ahmed.nanoerp.model;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
@Table(name = "products")
public class Product {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  public enum Category { ELECTRONICS, FASHION, BEAUTY, HOME, SPORTS, BOOKS, TOYS, FOOD,
                         AUTOMOTIVE, HEALTH, PETS, ART, OFFICE, GARDEN, JEWELRY, BABY, MUSIC }
  public enum Status { DRAFT, PUBLISHED, ARCHIVED, SUSPENDED }

  // many products has one store
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "store_id", foreignKey = @ForeignKey(name = "STORE_PRODUCT_FK"), nullable = false)
  private Store store;

  @NotBlank @Column(nullable=false, length=64)
  private String sku;

  @NotBlank @Column(nullable=false, length=200)
  private String name;

  @Column(length=220, unique=true)
  private String slug;

  @Column(length=500)
  private String shortDescription;

  @Lob
  private String description; // or: @Column(columnDefinition="TEXT")

  @NotNull @Enumerated(EnumType.STRING)
  private Category category;

  // Money – set precision/scale
  @NotNull @Column(precision = 19, scale = 2)
  private BigDecimal price;

  @Version
  private Long version;

  // Optional internal cost
  @Column(precision = 19, scale = 2)
  private BigDecimal cost;

  @NotNull @Enumerated(EnumType.STRING)
  private Status status = Status.DRAFT;
  @NotNull
  @PositiveOrZero 
  @Column(name = "stock_quantity")
  private Integer stockQuantity;

  // Dimensions (document units; e.g., cm, kg)
  @NotNull @PositiveOrZero private BigDecimal weight;
  @NotNull @PositiveOrZero private BigDecimal length;
  @NotNull @PositiveOrZero private BigDecimal width;
  @NotNull @PositiveOrZero private BigDecimal height;

  private Instant createdAt;
  private Instant updatedAt;

  // one product have many pictures
  @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<ProductImage> images = new ArrayList<>();
  
  @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval= true)
  private List<CartItems> cartItems = new ArrayList<>();
  @PrePersist
  public void onCreate() {
    createdAt = Instant.now();
    updatedAt = createdAt;
  }

  @PreUpdate
  public void onUpdate() {
    updatedAt = Instant.now();
  }

  // -- getters & setters --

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

  public Category getCategory() { return category; }
  public void setCategory(Category category) { this.category = category; }

  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }

  public BigDecimal getCost() { return cost; }
  public void setCost(BigDecimal cost) { this.cost = cost; }

  public Status getStatus() { return status; }
  public void setStatus(Status status) { this.status = status; }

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

  public List<ProductImage> getImages() { return images; }
  public void setImages(List<ProductImage> images) { this.images = images; }

  public Store getStore() { return store; }
  public void setStore(Store store) { this.store = store; }

  public List<CartItems> getCartItems() { return cartItems; }
  public void setCartItems(List<CartItems> cartItems) { this.cartItems = cartItems; }
}
