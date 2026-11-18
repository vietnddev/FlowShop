package com.flowiee.pms.product.repository;

import com.flowiee.pms.product.entity.ProductDetail;
import com.flowiee.pms.product.model.ProductVariantSearchRequest;
import com.flowiee.pms.product.specification.ProductVariantSpecification;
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
public class ProductVariantCriteriaRepository {

    private final EntityManager mvEntityManager;

    public Page<ProductDetail> findAll(ProductVariantSearchRequest request, Pageable pageable) {
        CriteriaBuilder cb = mvEntityManager.getCriteriaBuilder();

        // Data query
        CriteriaQuery<ProductDetail> query = cb.createQuery(ProductDetail.class);

        Root<ProductDetail> root = query.from(ProductDetail.class);

        query.select(root)
                .where(ProductVariantSpecification.toPredicate(cb, root, request))
                .distinct(true)
                .orderBy(cb.asc(root.get("variantName")));

        TypedQuery<ProductDetail> typedQuery = mvEntityManager.createQuery(query);

        typedQuery.setHint(JpaHints.FETCH_GRAPH, buildEntityGraph());

        if (pageable.isPaged()) {
            typedQuery.setFirstResult((int) pageable.getOffset());
            typedQuery.setMaxResults(pageable.getPageSize());
        }

        List<ProductDetail> results = typedQuery.getResultList();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<ProductDetail> countRoot = countQuery.from(ProductDetail.class);

        countQuery.select(cb.countDistinct(countRoot))
                .where(ProductVariantSpecification.toPredicate(cb, countRoot, request));

        Long totalRecords = mvEntityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(results, pageable, totalRecords);
    }

    private EntityGraph<ProductDetail> buildEntityGraph() {
        EntityGraph<ProductDetail> graph =
                mvEntityManager.createEntityGraph(ProductDetail.class);

        graph.addSubgraph("product")
                .addAttributeNodes("productType", "unit", "brand");

        graph.addSubgraph("color");
        graph.addSubgraph("size");
        graph.addSubgraph("fabricType");
        graph.addSubgraph("priceList");

        return graph;
    }
}