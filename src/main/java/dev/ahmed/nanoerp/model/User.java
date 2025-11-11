package dev.ahmed.nanoerp.model;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

@Entity
@Table(name = "users")
public class User {
    public enum Role{
        SELLER, BUYER
    }
    public enum GENDER{
        MALE,FEMALE
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private GENDER gender;

    @NotBlank
    @Column(nullable=false, length=120)
    private String fullName;

    @Email @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Role role;

    @NotBlank
    @Column(name = "password_hash" ,nullable=false, length = 255)
    private String passwordHash;

    @Past
    private LocalDate birthdate;

    @OneToMany(mappedBy = "buyer", fetch = FetchType.LAZY)
    private Set<Order> buyerOrders = new HashSet<>();
    
    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private Set<Order> sellerOrders = new HashSet<>();

    private boolean isActive=true;

    @OneToOne(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Cart cart;

    private Instant updatedAt;
    private Instant createdAt;

    @OneToMany(fetch = FetchType.LAZY ,mappedBy= "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List <Store> store;
    
    @PrePersist void onCreate(){createdAt = updatedAt = Instant.now(); }
    @PreUpdate void onUpdate(){updatedAt = Instant.now();}
    
        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }

        public String getPassword() {
            return passwordHash;
        }

        public void setPassword(String password) {
            this.passwordHash = password;
        }

        public LocalDate getbirthdate() {
            return birthdate;
        }

        public void setbirthdate(LocalDate birthdate) {
            this.birthdate = birthdate;
        }

        public boolean isActive() {
            return isActive;
        }

        public void setActive(boolean active) {
            isActive = active;
        }

        public Instant getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(Instant updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(Instant createdAt) {
            this.createdAt = createdAt;
        }

         public GENDER getGender(){
            return gender;
        }
        public void setGender(GENDER gender){
            this.gender=gender;
        }

        public List <Store>getStores(){
            return this.store;
        }

        public void setStores(List<Store> stores) {
            this.store = stores;
        }

        public Cart getCart() {
            return cart;
        }

        public void setCart(Cart cart) {
            this.cart = cart;
        }

        public Set<Order> getBuyerOrders() {
            return buyerOrders;
        }

        public void setBuyerOrders(Set<Order> buyerOrders) {
            this.buyerOrders = buyerOrders;
        }

        public Set<Order> getSellerOrders() {
            return sellerOrders;
        }

        public void setSellerOrders(Set<Order> sellerOrders) {
            this.sellerOrders = sellerOrders;
        }

}
