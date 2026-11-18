package com.flowiee.pms.product.dto;

import com.flowiee.pms.shared.base.BaseDTO;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@NoArgsConstructor
@Getter
@Setter
public class ProductInventoryDTO extends BaseDTO implements Serializable {
    private Long productVariantId;
    private Integer onHandQuantity;
    private Integer reservedQuantity;
    private Integer defectiveQuantity;
    private Integer reorderLevel;
}