package ru.supplymanagement.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "deliveries")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false, foreignKey = @ForeignKey(name = "fk_deliveries_supplier"))
    private Supplier supplier;

    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "delivery", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<DeliveryItem> items = new ArrayList<>();

    protected Delivery() {
    }

    public Delivery(Supplier supplier, LocalDate deliveryDate) {
        this.supplier = supplier;
        this.deliveryDate = deliveryDate;
    }

    @PrePersist
    private void onCreate() {
        createdAt = Instant.now();
    }

    public void addItem(DeliveryItem item) {
        items.add(item);
        item.setDelivery(this);
    }

    public Long getId() {
        return id;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<DeliveryItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
