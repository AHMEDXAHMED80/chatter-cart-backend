package dev.ahmed.nanoerp.model;

import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "cart",
    uniqueConstraints = {@UniqueConstraint(columnNames = "user_id")}
)
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name="CART_USER_FK"))
    private User owner;
    @OneToMany(mappedBy = "cart")
    private List<CartItems> items;
    @Column(name = "total_amount", nullable = false)
    private BigDecimal TotalAmount;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void createdAt(){
        createdAt = Instant.now();
        updatedAt = createdAt;  
    }

    @PreUpdate
    public void updatedAt(){
        updatedAt =Instant.now();
    }

    
    // Default Constructor
    public Cart() {}
    
    // Parameterized Constructor
    public Cart(User owner) {
        this.owner = owner;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getOwner() {
        return owner;
    }
    
    public void setOwner(User owner) {
        this.owner = owner;
    }
    
    public List<CartItems> getItems() {
        return items;
    }
    
    public void setItems(List<CartItems> items) {
        this.items = items;
    }

    public void setCreatedAt(Instant createdAt){
        this.createdAt =createdAt;
    }

    public Instant getcreatedAt(){
        return this.createdAt;
    }

    public void setTotalAmount(BigDecimal TotalAmount){
        this.TotalAmount = TotalAmount;
    }
    public  BigDecimal getTotalAmount(){
        return this.TotalAmount;
    }

    
}
