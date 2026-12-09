package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;

@ApplicationScoped
public class FulfilmentAssignmentService implements PanacheRepository<FulfilmentAssignment> {
        @PersistenceContext EntityManager entityManager;

        @Transactional
        public FulfilmentAssignment assign(Long productId, Long storeId, String businessUnitCode) {
        Product product = entityManager.find(Product.class, productId);
        if (product == null) throw new WebApplicationException("Product not found: " + productId, 404);
        Store store = Store.findById(storeId);
        if (store == null) throw new WebApplicationException("Store not found: " + storeId, 404);
        DbWarehouse warehouse = entityManager.createQuery(
                        "select w from DbWarehouse w where w.businessUnitCode = :code and w.archivedAt is null", DbWarehouse.class)
                .setParameter("code", businessUnitCode).getResultStream().findFirst().orElse(null);
        if (warehouse == null) throw new WebApplicationException("Active warehouse not found: " + businessUnitCode, 404);

        if (count("product.id = ?1 and store.id = ?2 and warehouse.id = ?3", productId, storeId, warehouse.id) > 0) {
            throw new WebApplicationException("This product/store/warehouse assignment already exists", 409);
        }
        long warehousesForProduct = countDistinct("warehouse.id", "product.id = ?1 and store.id = ?2", productId, storeId);
        if (warehousesForProduct >= 2) throw new WebApplicationException("A product can use at most 2 warehouses per store", 400);
        long warehousesForStore = countDistinct("warehouse.id", "store.id = ?1", storeId);
        if (warehousesForStore >= 3) throw new WebApplicationException("A store can use at most 3 warehouses", 400);
        long productsForWarehouse = countDistinct("product.id", "warehouse.id = ?1", warehouse.id);
        if (productsForWarehouse >= 5) throw new WebApplicationException("A warehouse can store at most 5 product types", 400);

        FulfilmentAssignment assignment = new FulfilmentAssignment();
        assignment.product = product;
        assignment.store = store;
        assignment.warehouse = warehouse;
        persist(assignment);
        return assignment;
    }

        public List<FulfilmentAssignment> listForStore(Long storeId) {
        return list("store.id = ?1", storeId);
    }

        private long countDistinct(String field, String where, Object... parameters) {
        String jpql = "select count(distinct a." + field + ") from FulfilmentAssignment a where a." + where;
        var query = entityManager.createQuery(jpql, Long.class);
        for (int i = 0; i < parameters.length; i++) query.setParameter(i + 1, parameters[i]);
        return query.getSingleResult();
    }
}
