package com.flowiee.pms.product.dto;

import com.flowiee.pms.shared.base.BaseDTO;
import com.flowiee.pms.product.enums.ProductStatus;
import com.flowiee.pms.system.dto.CategoryDTO;
import com.flowiee.pms.promotion.dto.VoucherInfoDTO;
import com.flowiee.pms.supplier.dto.SupplierDTO;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductDTO extends BaseDTO implements Serializable {
    String productCode;
    String productCategory;
    CategoryDTO productType;
    CategoryDTO brand;
    CategoryDTO unit;
    String productName;
    LocalDate releaseDate;
    String gender;
    Boolean isSaleOff;
    Boolean isHotTrend;
    String returnPolicy;
    Long variantDefault;
    String internalNote;
    SupplierDTO supplier;
    String imageActive;
    Integer stockQty = 0;
    Integer soldQty = 0;
    Integer defectiveQty = 0;
    Integer reservedQty = 0;
    Integer availableQty = 0;
    String description;
    ProductStatus status;
    String statusCode;
    String statusName;
    List<VoucherInfoDTO> listVoucherInfoApply;

    List<ProductVariantDTO> variants;
    List<ProductAttributeDTO> attributes;
    List<ProductImageDTO> images;

    public ProductDTO(Long id) {
        this.id = id;
    }

	@Override
	public String toString() {
		return "ProductDTO [" + super.getId() + "]";
	}
}