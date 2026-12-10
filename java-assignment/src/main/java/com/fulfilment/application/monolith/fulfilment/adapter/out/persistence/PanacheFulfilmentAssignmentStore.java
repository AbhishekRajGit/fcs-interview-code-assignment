package com.fulfilment.application.monolith.fulfilment.adapter.out.persistence;

import com.fulfilment.application.monolith.fulfilment.domain.model.*;
import com.fulfilment.application.monolith.fulfilment.domain.port.FulfilmentAssignmentStore;
import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

/** Panache/JPA outbound adapter implementing the persistence port. */
@ApplicationScoped
public class PanacheFulfilmentAssignmentStore
        implements FulfilmentAssignmentStore, PanacheRepository<FulfilmentAssignmentEntity> {

    @PersistenceContext
    EntityManager entityManager;

    @Override
    public ProductReference findProduct(Long productId) {
        Product product = entityManager.find(Product.class, productId);
        return product == null ? null : new ProductReference(product.id, product.name);
    }

    @Override
    public StoreReference findStore(Long storeId) {
        Store store = Store.findById(storeId);
        return store == null ? null : new StoreReference(store.id, store.name);
    }

    @Override
    public WarehouseReference findActiveWarehouse(String businessUnitCode) {
        DbWarehouse warehouse = entityManager.createQuery(
                "select w from DbWarehouse w "
                        + "where w.businessUnitCode = :code and w.archivedAt is null",
                DbWarehouse.class)
                .setParameter("code", businessUnitCode)
                .getResultStream()
                .findFirst()
                .orElse(null);
        return warehouse == null ? null
                : new WarehouseReference(warehouse.id, warehouse.businessUnitCode);
    }

    @Override
    public boolean assignmentExists(Long productId, Long storeId, Long warehouseId) {
        return count("product.id = ?1 and store.id = ?2 and warehouse.id = ?3",
                productId, storeId, warehouseId) > 0;
    }

    @Override
    public long countDistinctWarehousesForProductAndStore(Long productId, Long storeId) {
        return countDistinct("warehouse.id", "product.id = ?1 and store.id = ?2",
                productId, storeId);
    }

    @Override
    public long countDistinctWarehousesForStore(Long storeId) {
        return countDistinct("warehouse.id", "store.id = ?1", storeId);
    }

    @Override
    public long countDistinctProductsForWarehouse(Long warehouseId) {
        return countDistinct("product.id", "warehouse.id = ?1", warehouseId);
    }

    @Override
    public FulfilmentAssignment save(FulfilmentAssignment assignment) {
        FulfilmentAssignmentEntity entity = new FulfilmentAssignmentEntity();
        entity.product = entityManager.getReference(Product.class, assignment.product().id());
        entity.store = entityManager.getReference(Store.class, assignment.store().id());
        entity.warehouse = entityManager.getReference(DbWarehouse.class, assignment.warehouse().id());
        persist(entity);
        return toDomain(entity);
    }

    @Override
    public List<FulfilmentAssignment> findByStore(Long storeId) {
        return list("store.id = ?1", storeId).stream().map(this::toDomain).toList();
    }

    private FulfilmentAssignment toDomain(FulfilmentAssignmentEntity entity) {
        return new FulfilmentAssignment(
                entity.id,
                new ProductReference(entity.product.id, entity.product.name),
                new StoreReference(entity.store.id, entity.store.name),
                new WarehouseReference(entity.warehouse.id, entity.warehouse.businessUnitCode));
    }

    private long countDistinct(String field, String where, Object... parameters) {
        String jpql = "select count(distinct a." + field
                + ") from FulfilmentAssignmentEntity a where a." + where;
        var query = entityManager.createQuery(jpql, Long.class);
        for (int index = 0; index < parameters.length; index++) {
            query.setParameter(index + 1, parameters[index]);
        }
        return query.getSingleResult();
    }
}
