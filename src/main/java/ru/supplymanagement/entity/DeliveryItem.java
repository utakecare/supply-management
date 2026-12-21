package ru.supplymanagement.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "delivery_items", uniqueConstraints = @UniqueConstraint(
        name = "uk_delivery_items_delivery_product",
        columnNames = {"delivery_id", "product_id"}))
public class DeliveryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false, foreignKey = @ForeignKey(name = "fk_delivery_items_delivery"))
    private Delivery delivery;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_delivery_items_product"))
    private Product product;

    @Column(name = "weight_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal weightKg;

    @Column(name = "price_per_kg", nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerKg;

    @Column(name = "cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal cost;

    protected DeliveryItem() {
    }

    public DeliveryItem(Product product, BigDecimal weightKg, BigDecimal pricePerKg, BigDecimal cost) {
        this.product = product;
        this.weightKg = weightKg;
        this.pricePerKg = pricePerKg;
        this.cost = cost;
    }

    public Long getId() {
        return id;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public BigDecimal getCost() {
        return cost;
    }
}
