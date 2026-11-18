package com.flowiee.pms.product.mapper;

import com.flowiee.pms.product.dto.ProductInventoryDTO;
import com.flowiee.pms.product.entity.ProductInventory;

public class ProductInventoryConverter {
    public static ProductInventoryDTO toDto(ProductInventory pInput) {
        ProductInventoryDTO dto = new ProductInventoryDTO();
        dto.setProductVariantId(pInput.getVariant().getId());
        dto.setOnHandQuantity(pInput.getOnHandQuantity());
        dto.setReservedQuantity(pInput.getReservedQuantity());
        dto.setDefectiveQuantity(pInput.getDefectiveQuantity());
        dto.setReorderLevel(pInput.getReorderLevel());

        return dto;
    }
}