package com.flowiee.pms.product.dto;

import com.flowiee.pms.media.entity.FileStorage;
import com.flowiee.pms.shared.util.FileUtils;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProductImageDTO {
    private Long id;
    private String url;

    public ProductImageDTO() {}

    public ProductImageDTO(Long id, String url) {
        this.id = id;
        this.url = url;
    }

    public static ProductImageDTO toDto(FileStorage entity) {
        return new ProductImageDTO(entity.getId(), FileUtils.getImageUrl(entity, true));
    }

    public static List<ProductImageDTO> toDTOs(List<FileStorage> entities) {
        List<ProductImageDTO> imageDTOs = new ArrayList<>();
        if (CollectionUtils.isEmpty(entities)) {
            return imageDTOs;
        }
        for (FileStorage p : entities) {
            imageDTOs.add(toDto(p));
        }
        return imageDTOs;
    }
}