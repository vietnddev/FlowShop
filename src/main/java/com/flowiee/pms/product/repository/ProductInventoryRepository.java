package com.flowiee.pms.product.repository;

import com.flowiee.pms.product.dto.ProductInventorySummaryDTO;
import com.flowiee.pms.product.entity.ProductInventory;
import com.flowiee.pms.shared.base.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductInventoryRepository extends BaseRepository<ProductInventory, Long> {
    @Query("from ProductInventory i where (i.variant.deletedAt is null and i.variant.deletedBy is null)")
    Page<ProductInventory> findAll(Pageable pageable);

    Optional<ProductInventory> findByVariantId(Long variantId);

    boolean existsByVariantId(Long variantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from ProductInventory i where i.variant.id = :variantId")
    Optional<ProductInventory> findByVariantIdForUpdate(@Param("variantId") Long variantId);

    @Query("select i from ProductInventory i where i.variant.id in (:variantIds)")
    List<ProductInventory> findByVariantIds(@Param("variantIds") List<Long> variantIds);

    @Query("select coalesce(sum(od.quantity), 0) from OrderDetail od " +
           "where od.productDetail.id = :productVariantId" +
           "    and od.order.orderStatus = com.flowiee.pms.order.enums.OrderStatus.COMPLETED")
    Integer getSoldQtyByVariant(@Param("productVariantId") Long productVariantId);

    @Query("select coalesce(sum(od.quantity), 0) from OrderDetail od " +
           "where od.productDetail.product.id = :productId" +
           "    and od.order.orderStatus = com.flowiee.pms.order.enums.OrderStatus.COMPLETED")
    Integer getSoldQtyByProduct(@Param("productId") Long productId);

    @Query("""
    select new com.flowiee.pms.product.dto.ProductInventorySummaryDTO(
        i.variant.product.id,
        coalesce(sum(i.onHandQuantity), 0),
        coalesce(sum(i.reservedQuantity), 0),
        coalesce(sum(i.defectiveQuantity), 0),
        coalesce(sum(i.onHandQuantity - i.reservedQuantity - i.defectiveQuantity), 0),
        (select coalesce(sum(od.quantity), 0)
            from OrderDetail od
            where od.productDetail.product.id = i.variant.product.id
              and od.order.orderStatus =
                  com.flowiee.pms.order.enums.OrderStatus.COMPLETED
        )
    )
    from ProductInventory i
    where i.variant.product.id in :productIds
    group by i.variant.product.id""")
    List<ProductInventorySummaryDTO> getSummaryByProductIds(@Param("productIds") List<Long> productIds);
}