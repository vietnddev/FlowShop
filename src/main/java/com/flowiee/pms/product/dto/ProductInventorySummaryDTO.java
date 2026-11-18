package com.flowiee.pms.product.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProductInventorySummaryDTO {
    private Long productId;
    private Integer onHandQty;
    private Integer reservedQty;
    private Integer defectiveQty;
    private Integer availableQty;
    private Integer soldQty;

    public ProductInventorySummaryDTO(Long productId, Long onHandQty, Long reservedQty, Long defectiveQty, Long availableQty, Long soldQty) {
        this.productId = productId;
        this.onHandQty = onHandQty.intValue();
        this.reservedQty = reservedQty.intValue();
        this.defectiveQty = defectiveQty.intValue();
        this.availableQty = availableQty.intValue();
        this.soldQty = soldQty.intValue();
    }
}