package com.flowiee.pms.product.mapper;

import com.flowiee.pms.supplier.dto.SupplierDTO;
import com.flowiee.pms.supplier.entity.Supplier;
import com.flowiee.pms.system.dto.CategoryDTO;
import com.flowiee.pms.product.entity.Product;
import com.flowiee.pms.product.dto.ProductDTO;
import com.flowiee.pms.system.entity.Category;

import java.util.ArrayList;
import java.util.List;

public class ProductConvert {
    public static ProductDTO toDto(Product pInput) {
        ProductDTO dto = new ProductDTO();
        if (pInput == null) {
            return dto;
        }

        Category lvProductType = pInput.getProductType();
        Category lvBrand = pInput.getBrand();
        Category lvUnit = pInput.getUnit();
        Supplier lvSupplier = pInput.getSupplier();

        dto.setId(pInput.getId());
        if (lvProductType != null) dto.setProductType(new CategoryDTO(lvProductType.getId(), lvProductType.getName()));
        if (lvBrand != null) dto.setBrand(new CategoryDTO(lvBrand.getId(), lvBrand.getName()));
        if (lvUnit != null) dto.setUnit(new CategoryDTO(lvUnit.getId(), lvUnit.getName()));
        dto.setProductName(pInput.getProductName());
        dto.setProductCode(pInput.getProductCode());
        dto.setReleaseDate(pInput.getReleaseDate());
        dto.setGender(pInput.getGender());
        dto.setIsSaleOff(pInput.getIsSaleOff());
        dto.setIsHotTrend(pInput.getIsHotTrend());
        dto.setReturnPolicy(pInput.getReturnPolicy());
        dto.setInternalNote(pInput.getInternalNote());
        dto.setVariantDefault(pInput.getVariantDefault());
        dto.setStatus(pInput.getStatus());
        dto.setStatusCode(pInput.getStatus().name());
        dto.setStatusName(pInput.getStatus().getLabel());
        dto.setCreatedAt(pInput.getCreatedAt());
        dto.setCreatedBy(pInput.getCreatedBy());
        if (lvSupplier != null) {
            dto.setSupplier(new SupplierDTO(pInput.getSupplier().getId(), pInput.getSupplier().getName()));
        }

        return dto;
    }

    public static List<ProductDTO> toDTOs(List<Product> entities) {
        List<ProductDTO> dtoList = new ArrayList<>();
        if (entities != null) {
            for (Product p : entities) {
                dtoList.add(toDto(p));
            }
        }
        return dtoList;
    }
}