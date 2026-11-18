package com.flowiee.pms.product.model;

import com.flowiee.pms.product.dto.ProductAttributeDTO;
import com.flowiee.pms.product.dto.ProductPriceDTO;
import com.flowiee.pms.product.dto.ProductVariantDTO;
import com.flowiee.pms.product.enums.ProductStatus;
import com.flowiee.pms.system.dto.CategoryDTO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ProductUpdateReq {
    private Long productId;
    private String productName;
    private String returnPolicy;
    private String internalNote;
    private String gender;
    private Long supplierId;
    private LocalDate releaseDate;
    private String description;
    private List<Variant> variants = new ArrayList<>();
    private List<Attribute> attributes = new ArrayList<>();
    private List<Long> deletedVariantIds = new ArrayList<>();
    private List<Long> deletedAttributeIds = new ArrayList<>();

    @Getter
    @Setter
    public static class Variant {
        private Long id;
        private String variantCode;
        private Long colorId;
        private Long sizeId;
        private Long fabricTypeId;
        private String sku;
        private String barcode;
        private Integer storageQty;
        private Integer reorderLevel;
        private BigDecimal retailPrice;
        private BigDecimal wholesalePrice;
        private BigDecimal costPrice;
        private ProductStatus status;
        private String note;

        public static ProductVariantDTO toDto(Variant pInput) {
            return ProductVariantDTO.builder()
                    .color(new CategoryDTO(pInput.getColorId()))
                    .size(new CategoryDTO(pInput.getSizeId()))
                    .fabricType(new CategoryDTO(pInput.getFabricTypeId()))
                    .sku(pInput.getSku())
                    .barcode(pInput.getBarcode())
                    .storageQty(pInput.getStorageQty())
                    .reorderLevel(pInput.getReorderLevel())
                    .note(pInput.getNote())
                    .price(ProductPriceDTO.builder()
                            .retailPrice(pInput.getRetailPrice())
                            .wholesalePrice(pInput.getWholesalePrice())
                            .costPrice(pInput.getCostPrice())
                            .build())
                    .status(ProductStatus.INA)
                    .build();
        }
    }

    @Getter
    @Setter
    public static class Attribute {
        private Long id;
        private String attributeName;
        private String attributeValue;
        private String note;
        private Integer sort;
        private Boolean status;

        public static ProductAttributeDTO toDto(Attribute pInput) {
            return ProductAttributeDTO.builder()
                    .attributeName(pInput.getAttributeName())
                    .attributeValue(pInput.getAttributeValue())
                    .note(pInput.getNote())
                    .sort(pInput.getSort())
                    .build();
        }
    }
}