package com.fulfilment.application.monolith.fulfilment.adapter.out.persistence;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "fulfilment_assignment",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_fulfilment_product_store_warehouse",
           columnNames = {"product_id", "store_id", "warehouse_id"}))
public class FulfilmentAssignmentEntity extends PanacheEntity {
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    public Product product;

    @ManyToOne(optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    public Store store;

    @ManyToOne(optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    public DbWarehouse warehouse;
}
