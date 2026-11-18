package com.flowiee.pms.product.specification;

import com.flowiee.pms.product.entity.Product;
import com.flowiee.pms.product.entity.ProductDetail;
import com.flowiee.pms.product.model.ProductSearchRequest;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {
    private ProductSpecification() {
    }

    public static Predicate toPredicate(CriteriaBuilder cb, Root<Product> root, ProductSearchRequest request) {
        List<Predicate> predicates = new ArrayList<>();

        predicates.add(cb.isNull(root.get("deletedAt")));
        predicates.add(cb.isNull(root.get("deletedBy")));

        if (StringUtils.hasText(request.getTxtSearch())) {
            predicates.add(
                    cb.like(
                            cb.lower(root.get("productName")),
                            "%" + request.getTxtSearch().trim().toLowerCase() + "%"
                    )
            );
        }

        if (request.getBrandId() != null) {
            predicates.add(cb.equal(root.get("brand").get("id"), request.getBrandId()));
        }

        if (request.getProductTypeId() != null) {
            predicates.add(cb.equal(root.get("productType").get("id"), request.getProductTypeId()));
        }

        if (request.getUnitId() != null) {
            predicates.add(cb.equal(root.get("unit").get("id"), request.getUnitId()));
        }

        if (StringUtils.hasText(request.getGender())) {
            predicates.add(cb.equal(root.get("gender"), request.getGender()));
        }

        if (request.getIsSaleOff() != null) {
            predicates.add(cb.equal(root.get("isSaleOff"), request.getIsSaleOff()));
        }

        if (request.getIsHotTrend() != null) {
            predicates.add(cb.equal(root.get("isHotTrend"), request.getIsHotTrend()));
        }

        if (StringUtils.hasText(request.getStatus())) {
            predicates.add(cb.equal(root.get("status"), request.getStatus()));
        }

        // Variant filters
        if (request.getSizeId() != null || request.getColorId() != null) {
            Join<Product, ProductDetail> variantJoin = root.join("productVariantList", JoinType.INNER);

            if (request.getSizeId() != null) {
                predicates.add(cb.equal(
                        variantJoin.get("size").get("id"),
                        request.getSizeId()
                ));
            }

            if (request.getColorId() != null) {
                predicates.add(cb.equal(
                        variantJoin.get("color").get("id"),
                        request.getColorId()
                ));
            }
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}