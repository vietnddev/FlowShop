package com.flowiee.pms.product.controller;

import com.flowiee.pms.media.entity.FileStorage;
import com.flowiee.pms.media.service.FileStorageService;
import com.flowiee.pms.product.dto.*;
import com.flowiee.pms.product.service.*;
import com.flowiee.pms.shared.base.BaseController;
import com.flowiee.pms.shared.constant.Constants;
import com.flowiee.pms.product.entity.ProductHistory;
import com.flowiee.pms.shared.response.AppResponse;
import com.flowiee.pms.product.model.ProductSearchRequest;
import com.flowiee.pms.shared.util.FileUtils;
import com.flowiee.pms.system.model.EximResult;
import com.flowiee.pms.shared.exception.AppException;
import com.flowiee.pms.system.service.ExportService;
import com.flowiee.pms.system.service.ImportService;
import com.flowiee.pms.shared.enums.ErrorCode;
import com.flowiee.pms.shared.enums.TemplateExport;
import com.flowiee.pms.product.mapper.ProductConvert;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.responses.ApiResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("${app.api.prefix}/product")
@Tag(name = "Product API", description = "Quản lý sản phẩm")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ProductController extends BaseController {
    @Autowired
    @NonFinal
    @Qualifier("productExportServiceImpl")
    ExportService mvExportService;
    @Autowired
    @NonFinal
    @Qualifier("productImportServiceImpl")
    ImportService mvImportService;
    ProductService mvProductService;
    ProductHistoryService mvProductHistoryService;
    ProductRelatedService mvProductRelatedService;
    ProductVariantService mvProductVariantService;
    ProductImageService mvProductImageService;
    FileStorageService mvImageService;

    @Operation(summary = "Find all products")
    @GetMapping("/all")
    @PreAuthorize("@vldModuleProduct.readProduct(true)")
    public AppResponse<List<ProductDTO>> findProducts(@RequestParam(name = Constants.PAGE_SIZE, required = false, defaultValue = Constants.DEFAULT_PSIZE) Integer pageSize,
                                                      @RequestParam(name = Constants.PAGE_NUM, required = false, defaultValue = Constants.DEFAULT_PNUM) Integer pageNum,
                                                      @RequestParam(value = "txtSearch", required = false) String txtSearch,
                                                      @RequestParam(value = "brandId", required = false) Long pBrand,
                                                      @RequestParam(value = "productTypeId", required = false) Long pProductType,
                                                      @RequestParam(value = "colorId", required = false) Long pColor,
                                                      @RequestParam(value = "sizeId", required = false) Long pSize,
                                                      @RequestParam(value = "unitId", required = false) Long pUnit,
                                                      @RequestParam(value = "gender", required = false) String pGender,
                                                      @RequestParam(value = "salesOff", required = false) Boolean pIsSalesOff,
                                                      @RequestParam(value = "hotTrend", required = false) Boolean pIsHotTrend,
                                                      @RequestParam(value = "fullInfo", required = false) Boolean fullInfo) {
        try {
            if (fullInfo != null && !fullInfo) {
                return AppResponse.success(ProductConvert.convertToDTOs(mvProductService.findProductsIdAndProductName()));
            }
            Page<ProductDTO> productPage = mvProductService.findAll(ProductSearchRequest.builder()
                    .pageSize(pageSize).pageNum(pageNum - 1).txtSearch(txtSearch)
                    .brandId(pBrand).productTypeId(pProductType).colorId(pColor)
                    .sizeId(pSize).unitId(pUnit).gender(pGender)
                    .isSaleOff(pIsSalesOff).isHotTrend(pIsHotTrend).build(), true);
            return AppResponse.paged(productPage);
        } catch (RuntimeException ex) {
            throw new AppException(String.format(ErrorCode.SEARCH_ERROR_OCCURRED.getDescription(), "product"), ex);
        }
    }

    @Operation(summary = "Find detail products")
    @GetMapping("/{id}")
    @PreAuthorize("@vldModuleProduct.readProduct(true)")
    public AppResponse<ProductDTO> findDetailProduct(@PathVariable("id") Long productId) {
        return AppResponse.success(mvProductService.findById(productId, true));
    }

    @Operation(summary = "Create product")
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@vldModuleProduct.insertProduct(true)")
    public AppResponse<ProductDTO> createProduct(@RequestPart("product") ProductDTO pDto,
                                                 @RequestPart(value = "images", required = false) List<MultipartFile> pImages) throws IOException {
        ProductDTO lvCreatedProduct = mvProductService.save(pDto);
        if (!CollectionUtils.isEmpty(pImages)) {
            for (MultipartFile image : pImages) {
                mvProductImageService.saveImageProduct(image, lvCreatedProduct.getId(), false);
            }
        }
        return AppResponse.success(lvCreatedProduct);
    }

    @Operation(summary = "Update product")
    @PutMapping("/description/update/{id}")
    @PreAuthorize("@vldModuleProduct.updateProduct(true)")
    public AppResponse<String> updateProduct(@PathVariable("id") Long pProductId, @RequestBody ProductDTO pDTO) {
        return AppResponse.success(mvProductService.updateDescription(pProductId, pDTO.getDescription()));
    }

    //Added 2026/03/09
    @Operation(summary = "Update description of product")
    @PutMapping("/update/{id}")
    @PreAuthorize("@vldModuleProduct.updateProduct(true)")
    public AppResponse<ProductDTO> updateProduct(@RequestBody ProductDTO product, @PathVariable("id") Long productId) {
        return AppResponse.success(mvProductService.update(product, productId));
    }

    @Operation(summary = "Delete product")
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("@vldModuleProduct.deleteProduct(true)")
    public AppResponse<String> deleteProduct(@PathVariable("id") Long productId) {
        return AppResponse.success("Success: " + mvProductService.delete(productId));
    }

    @Operation(summary = "Get histories of product")
    @GetMapping(value = "/{productId}/history")
    @PreAuthorize("@vldModuleProduct.readProduct(true)")
    public AppResponse<List<ProductHistory>> getHistoryOfProduct(@PathVariable("productId") Long productId) {
        return AppResponse.success(mvProductHistoryService.findByProduct(productId));
    }

    @Operation(summary = "Add related product")
    @PostMapping("/{productId}/related/{relatedProductId}")
    public AppResponse<String> addRelatedProduct(@PathVariable Long productId, @PathVariable Long relatedProductId) {
        mvProductRelatedService.add(productId, relatedProductId);
        return AppResponse.success("Related product added successfully!");
    }

    @Operation(summary = "Get related product")
    @GetMapping("/{productId}/related")
    public AppResponse<List<ProductRelatedDTO>> getRelatedProducts(@PathVariable Long productId) {
        return AppResponse.success(mvProductRelatedService.get(productId));
    }

    @Operation(summary = "Delete related product")
    @GetMapping("/related/{relationId}")
    public AppResponse<String> removeRelatedProduct(@PathVariable Long relationId) {
        mvProductRelatedService.remove(relationId);
        return AppResponse.success("Related product deleted successfully!");
    }

    @GetMapping("/import/template")
    @PreAuthorize("@vldModuleProduct.readProduct(true)")
    public ResponseEntity<?> downloadTemplate() {
        EximResult model = mvExportService.exportToExcel(TemplateExport.IE_LIST_OF_PRODUCTS, null, true);
        return ResponseEntity.ok().headers(model.getHttpHeaders()).body(model.getContent());
    }

    @PostMapping("/import")
    @PreAuthorize("@vldModuleProduct.insertProduct(true)")
    public String importData(@RequestParam("file") MultipartFile file) {
        EximResult eximResult = mvImportService.importFromExcel(TemplateExport.IM_LIST_OF_PRODUCTS, file);
        return eximResult.getResultStatus();
    }

    @PostMapping("/import/approve")
    @PreAuthorize("@vldModuleProduct.insertProduct(true)")
    public String approveImportData() {
        return mvImportService.approveData();
    }

    @GetMapping("/export")
    @PreAuthorize("@vldModuleProduct.readProduct(true)")
    public ResponseEntity<?> exportData(@RequestParam(name = "productType", required = false) Long pProductTypeId,
                                        @RequestParam(name = "color", required = false) Long pColorId,
                                        @RequestParam(name = "size", required = false) Long pSizeId,
                                        @RequestParam(name = "fabricType", required = false) Long pFabricTypeId) {
        ProductVariantDTO condition = new ProductVariantDTO();
        condition.setProductTypeId(pProductTypeId);
        condition.setColorId(pColorId);
        condition.setSizeId(pSizeId);
        condition.setFabricTypeId(pFabricTypeId);

        EximResult result = mvExportService.exportToExcel(TemplateExport.IE_LIST_OF_PRODUCTS, condition, false);

        return ResponseEntity.ok().headers(result.getHttpHeaders()).body(result.getContent());
    }

    @Operation(summary = "Get storage history transaction")
    @GetMapping("/{productId}/storage-transaction")
    @PreAuthorize("@vldModuleProduct.readProduct(true)")
    public AppResponse<List<ProductVariantTempDTO>> getStorageHistoryTransaction(@PathVariable("productId") Long productId) {
        try {
            return AppResponse.success(mvProductVariantService.findStorageHistoryByProductId(productId));
        } catch (RuntimeException ex) {
            throw new AppException(String.format(ErrorCode.SEARCH_ERROR_OCCURRED.getDescription(), "product"), ex);
        }
    }

    @GetMapping("/generate/code")
    @PreAuthorize("@vldModuleProduct.insertProduct(true)")
    public AppResponse<String> generateProductCode(@RequestParam("productTypeId") Long productTypeId) {
        return AppResponse.success(mvProductService.generateProductCode(productTypeId));
    }

    @PostMapping(value = "/{productId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AppResponse<ProductImageDTO> uploadProductImage(@PathVariable Long productId, @RequestParam("image") MultipartFile image) throws IOException {
        FileStorage lvSavedImage = mvProductImageService.saveImageProduct(image, productId, false);

        ProductImageDTO imageDto = new ProductImageDTO();
        imageDto.setId(lvSavedImage.getId());
        imageDto.setUrl(FileUtils.getImageUrl(lvSavedImage, true));

        return AppResponse.success(imageDto);
    }

    @PutMapping(value = "/{productId}/images/{imageId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AppResponse<ProductImageDTO> changeImage(@PathVariable("productId") Long productId, @PathVariable("imageId") Long imageId,
                                           @RequestParam("image") MultipartFile image) {
        FileStorage lvChangedImage = mvProductImageService.changeImageProduct(image, imageId);

        ProductImageDTO imageDto = new ProductImageDTO();
        imageDto.setId(lvChangedImage.getId());
        imageDto.setUrl(FileUtils.getImageUrl(lvChangedImage, true));

        return AppResponse.success(imageDto);
    }

    @DeleteMapping("/{productId}/images/{imageId}")
    public AppResponse<String> deleteImage(@PathVariable("productId") Long productId, @PathVariable("imageId") Long imageId) {
        mvImageService.delete(imageId);
        return AppResponse.success("Successfully deleted image: " + imageId);
    }
}