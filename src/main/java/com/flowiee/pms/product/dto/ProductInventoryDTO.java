package com.flowiee.pms.product.dto;

import com.flowiee.pms.product.entity.ProductInventory;
import com.flowiee.pms.shared.base.BaseDTO;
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

    public static ProductInventoryDTO toDto(ProductInventory pInput) {
        ProductInventoryDTO dto = new ProductInventoryDTO();
        if (pInput == null) {
            return dto;
        }

        if (pInput.getVariant() != null) dto.setProductVariantId(pInput.getVariant().getId());
        dto.setOnHandQuantity(pInput.getOnHandQuantity());
        dto.setReservedQuantity(pInput.getReservedQuantity());
        dto.setDefectiveQuantity(pInput.getDefectiveQuantity());
        dto.setReservedQuantity(pInput.getReservedQuantity());

        return dto;
    }
}