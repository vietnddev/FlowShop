package com.flowiee.pms.product.dto;

import com.flowiee.pms.shared.base.BaseDTO;
import lombok.Data;

import java.io.Serializable;

@Data
public class ProductAttributeDTO extends BaseDTO implements Serializable {
    private Long productId;
    private String attributeName;
    private String attributeValue;
    private String note;
    private Integer sort;
    private Boolean status;
}