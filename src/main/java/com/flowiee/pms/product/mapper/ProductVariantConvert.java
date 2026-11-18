package com.flowiee.pms.product.mapper;

import com.flowiee.pms.product.dto.ProductInventoryDTO;
import com.flowiee.pms.product.entity.ProductDetail;
import com.flowiee.pms.product.dto.ProductVariantDTO;
import com.flowiee.pms.system.dto.CategoryDTO;
import com.flowiee.pms.system.entity.Category;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

public class ProductVariantConvert {
    public static ProductVariantDTO toDto(ProductDetail pInput) {
        ProductVariantDTO dto = new ProductVariantDTO();
        if (pInput == null) {
            return dto;
        }

        Category lvSize = pInput.getSize();
        Category lvColor = pInput.getColor();
        Category lvFabric = pInput.getFabricType();

        dto.setId(pInput.getId());
        //dto.setProduct(new ProductDTO(pInput.getProduct().getId()));
        dto.setProductId(pInput.getProduct().getId());
        dto.setSku(pInput.getSku());
        dto.setBarcode(pInput.getBarcode());
        dto.setVariantCode(pInput.getVariantCode());
        dto.setVariantName(pInput.getVariantName());
        if (lvSize != null) dto.setSize(new CategoryDTO(lvSize.getId(), lvSize.getName()));
        if (lvColor != null) dto.setColor(new CategoryDTO(lvColor.getId(), lvColor.getName()));
        if (lvFabric != null) dto.setFabricType(new CategoryDTO(lvFabric.getId(), lvFabric.getName()));

        dto.setNote(pInput.getNote());
        dto.setStatus(pInput.getStatus());
        dto.setWeight(pInput.getWeight());
        dto.setPattern(pInput.getPattern());
        dto.setDimensions(pInput.getDimensions());
        dto.setHeelHeight(pInput.getHeelHeight());
        dto.setExpiryDate(pInput.getExpiryDate());
        dto.setSoleMaterial(pInput.getSoleMaterial());
        dto.setUvProtection(pInput.getUvProtection());
        dto.setWarrantyPeriod(pInput.getWarrantyPeriod());
        dto.setOutOfStockDate(pInput.getOutOfStockDate());
        dto.setDiscontinuedDate(pInput.getDiscontinuedDate());
        dto.setIsLimitedEdition(pInput.getIsLimitedEdition());
        dto.setManufacturingDate(pInput.getManufacturingDate());
        dto.setIsMachineWashable(pInput.getIsMachineWashable());
        dto.setStorageInstructions(pInput.getStorageInstructions());
        dto.setManufacturingCountry(pInput.getManufacturingCountry());
        dto.setInventory(ProductInventoryDTO.toDto(pInput.getProductInventory()));

        return dto;
    }

    public static List<ProductVariantDTO> toDTOs(List<ProductDetail> pInput) {
        if (CollectionUtils.isEmpty(pInput)) {
            return new ArrayList<>();
        }
        return pInput.stream()
                .map(ProductVariantConvert::toDto)
                .toList();
    }
}