package com.flowiee.pms.product.repository;

import com.flowiee.pms.product.entity.Product;
import com.flowiee.pms.product.model.ProductSearchRequest;
import com.flowiee.pms.product.specification.ProductSpecification;
import com.flowiee.pms.shared.jpa.JpaHints;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityGraph;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.*;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ProductCriteriaRepository {
    private final EntityManager mvEntityManager;

    public Page<Product> findAll(ProductSearchRequest request, Pageable pageable) {
        CriteriaBuilder cb = mvEntityManager.getCriteriaBuilder();

        // Data query
        CriteriaQuery<Product> query = cb.createQuery(Product.class);
        Root<Product> root = query.from(Product.class);

        query.select(root)
                .where(ProductSpecification.toPredicate(cb, root, request))
                .distinct(true)
                .orderBy(cb.desc(root.get("createdAt")));

        EntityGraph<Product> graph = mvEntityManager.createEntityGraph(Product.class);
        graph.addSubgraph("brand");
        graph.addSubgraph("productType");
        graph.addSubgraph("unit");

        TypedQuery<Product> typedQuery = mvEntityManager.createQuery(query);
        typedQuery.setHint(JpaHints.FETCH_GRAPH, graph);

        if (pageable.isPaged()) {
            typedQuery.setFirstResult((int) pageable.getOffset());
            typedQuery.setMaxResults(pageable.getPageSize());
        }

        List<Product> products = typedQuery.getResultList();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Product> countRoot = countQuery.from(Product.class);

        countQuery.select(cb.countDistinct(countRoot))
                .where(ProductSpecification.toPredicate(cb, countRoot, request));

        Long totalRecords = mvEntityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(products, pageable, totalRecords);
    }
}