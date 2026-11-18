package com.flowiee.pms.product.repository;

import com.flowiee.pms.shared.base.BaseRepository;
import com.flowiee.pms.product.entity.ProductDescription;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductDescriptionRepository extends BaseRepository<ProductDescription, Long> {
    @Query("from ProductDescription where productId = :productId")
    ProductDescription findByProductId(@Param("productId") Long productId);

    @Modifying
    @Query("update ProductDescription set description = :description where productId = :productId")
    void updateDescription(@Param("productId") Long productId, @Param("description") String description);
}