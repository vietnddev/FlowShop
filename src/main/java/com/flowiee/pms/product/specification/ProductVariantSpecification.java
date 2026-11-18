package com.flowiee.pms.product.specification;

import com.flowiee.pms.product.entity.ProductDetail;
import com.flowiee.pms.product.entity.ProductInventory;
import com.flowiee.pms.product.model.ProductVariantSearchRequest;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class ProductVariantSpecification {
    private ProductVariantSpecification() {
    }

    public static Predicate toPredicate(CriteriaBuilder cb, Root<ProductDetail> root, ProductVariantSearchRequest request) {
        List<Predicate> predicates = new ArrayList<>();

        // Search variant code or name
        if (StringUtils.hasText(request.getTxtSearch())) {
            String keyword = "%" + request.getTxtSearch().trim().toLowerCase() + "%";

            predicates.add(
                    cb.or(
                            cb.like(cb.lower(root.get("variantCode")), keyword),
                            cb.like(cb.lower(root.get("variantName")), keyword)
                    )
            );
        }

        // Product
        if (request.getProductId() != null) {
            predicates.add(cb.equal(root.get("product").get("id"), request.getProductId()));
        }

        // Brand
        if (request.getBrandId() != null) {
            predicates.add(cb.equal(root.get("product").get("brand").get("id"), request.getBrandId()));
        }

        // Color
        if (request.getColorId() != null) {
            predicates.add(cb.equal(root.get("color").get("id"), request.getColorId()));
        }

        // Size
        if (request.getSizeId() != null) {
            predicates.add(cb.equal(root.get("size").get("id"), request.getSizeId()));
        }

        // Fabric type
        if (request.getFabricTypeId() != null) {
            predicates.add(cb.equal(root.get("fabricType").get("id"), request.getFabricTypeId()));
        }

        // Available for sales
//        if (request.getAvailableForSales() != null) {
//            Expression<Integer> availableQty = cb.diff(
//                    root.get("storageQty"),
//                    root.get("defectiveQty")
//            );
//
//            if (Boolean.TRUE.equals(request.getAvailableForSales())) {
//                predicates.add(cb.greaterThan(availableQty, 0));
//            } else {
//                predicates.add(cb.lessThanOrEqualTo(availableQty, 0));
//            }
//        }

        // Available for sales
        if (request.getAvailableForSales() != null) {
            Join<ProductDetail, ProductInventory> inventoryJoin = root.join("productInventory", JoinType.INNER);
            //Join<ProductDetail, ProductInventory> inventoryJoin = root.join("productInventory", JoinType.LEFT);

            Expression<Integer> availableQty = cb.diff(
                    cb.diff(
                            cb.coalesce(inventoryJoin.get("onHandQuantity"), 0),
                            cb.coalesce(inventoryJoin.get("reservedQuantity"), 0)
                    ),
                    cb.coalesce(inventoryJoin.get("defectiveQuantity"), 0)
            );

            if (Boolean.TRUE.equals(request.getAvailableForSales())) {
                predicates.add(cb.greaterThan(availableQty, 0));
            } else {
                predicates.add(cb.lessThanOrEqualTo(availableQty, 0));
            }
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}