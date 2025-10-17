package dev.ahmed.nanoerp.dto;

import java.time.Instant;

public class StoreResponse {
    
    private Long id;
    private String name;
    private String category;
    private String address;
    private byte[] logo;
    private String contactEmail;
    private String phone;
    private String description;
    private String ownerName;
    private Instant createdAt;


    public StoreResponse(Long id, String name, String category, String address, byte[] logo, String contactEmail, String phone, String description, String ownerName, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.address = address;
        this.logo = logo;
        this.contactEmail = contactEmail;
        this.phone = phone;
        this.description = description;
        this.ownerName=ownerName;
        this.createdAt = createdAt;
    }

    public StoreResponse(){};

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getAddress() {
        return address;
    }

    public byte[] getLogo() {
        return logo;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getPhone() {
        return phone;
    }

    public String getDescription() {
        return description;
    }

    public String getOwnerName(){
        return ownerName;
    }

    // follow Java getter naming conventions
    public Instant getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setLogo(byte[] logo) {
        this.logo = logo;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
