package com.flowiee.pms.product.service.impl;

import com.flowiee.pms.product.dto.*;
import com.flowiee.pms.product.entity.ProductDetail;
import com.flowiee.pms.product.entity.ProductInventory;
import com.flowiee.pms.product.enums.StockMovementType;
import com.flowiee.pms.product.enums.StockQuantityType;
import com.flowiee.pms.product.mapper.ProductInventoryConverter;
import com.flowiee.pms.product.mapper.ProductVariantConvert;
import com.flowiee.pms.product.model.ProductUpdateReq;
import com.flowiee.pms.product.repository.*;
import com.flowiee.pms.product.service.*;
import com.flowiee.pms.shared.base.BaseService;
import com.flowiee.pms.shared.enums.*;
import com.flowiee.pms.shared.exception.AppException;
import com.flowiee.pms.shared.exception.BadRequestException;
import com.flowiee.pms.shared.exception.DataInUseException;
import com.flowiee.pms.product.model.ProductSearchRequest;
import com.flowiee.pms.shared.util.CoreUtils;
import com.flowiee.pms.shared.util.SecurityUtils;
import com.flowiee.pms.supplier.entity.Supplier;
import com.flowiee.pms.supplier.repository.SupplierRepository;
import com.flowiee.pms.system.enums.CATEGORY;
import com.flowiee.pms.system.service.SystemLogService;
import com.flowiee.pms.product.entity.Product;
import com.flowiee.pms.product.entity.ProductDescription;
import com.flowiee.pms.system.entity.Category;
import com.flowiee.pms.media.entity.FileStorage;
import com.flowiee.pms.media.repository.FileStorageRepository;
import com.flowiee.pms.system.service.CategoryService;
import com.flowiee.pms.shared.util.ChangeLog;
import com.flowiee.pms.shared.util.FileUtils;
import com.flowiee.pms.product.mapper.ProductConvert;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProductServiceImpl extends BaseService<Product, ProductDTO, ProductRepository> implements ProductService {
    private final ProductDescriptionRepository mvProductDescriptionRepository;
    private final ProductCriteriaRepository mvProductCriteriaRepository;
    private final ProductInventoryRepository mvInventoryRepository;
    private final ProductAttributeService mvProductAttributeService;
    private final FileStorageRepository mvFileStorageRepository;
    private final ProductVariantService mvProductVariantService;
    private final ProductHistoryService mvProductHistoryService;
    private final ProductPriceService mvProductPriceService;
    private final SystemLogService mvSystemLogService;
    private final CategoryService mvCategoryService;
    private final ProductInventoryService productInventoryService;
    private final ProductStockMovementService mvProductStockMovementService;
    private final SupplierRepository mvSupplierRepository;

    public ProductServiceImpl(ProductRepository pProductRepository, ProductDescriptionRepository pProductDescriptionRepository, ProductAttributeService pProductAttributeService, @Lazy ProductVariantService pProductVariantService, ProductHistoryService pProductHistoryService, FileStorageRepository pFileStorageRepository, ProductPriceService pProductPriceService, SystemLogService pSystemLogService, CategoryService pCategoryService, ProductInventoryService productInventoryService,
                              ProductCriteriaRepository pProductCriteriaRepository,
                              ProductInventoryRepository pProductInventoryRepository,
                              ProductStockMovementService pProductStockMovementService,
                              SupplierRepository pSupplierRepository) {
        super(Product.class, ProductDTO.class, pProductRepository);
        this.mvProductDescriptionRepository = pProductDescriptionRepository;
        this.mvProductCriteriaRepository = pProductCriteriaRepository;
        this.mvInventoryRepository = pProductInventoryRepository;
        this.mvProductStockMovementService = pProductStockMovementService;
        this.mvProductAttributeService = pProductAttributeService;
        this.productInventoryService = productInventoryService;
        this.mvProductVariantService = pProductVariantService;
        this.mvProductHistoryService = pProductHistoryService;
        this.mvFileStorageRepository = pFileStorageRepository;
        this.mvProductPriceService = pProductPriceService;
        this.mvSystemLogService = pSystemLogService;
        this.mvCategoryService = pCategoryService;
        this.mvSupplierRepository = pSupplierRepository;
    }

    @Transactional
    @Override
    public Page<ProductDTO> findAll(ProductSearchRequest pRequest, boolean pFullInformation) {
        Pageable lvPageable = getPageable(pRequest.getPageNum(), pRequest.getPageSize(), Sort.by("createdAt").descending());

        Page<Product> lvProductPage = mvProductCriteriaRepository.findAll(pRequest, lvPageable);
        List<ProductDTO> lvDTOs = ProductConvert.toDTOs(lvProductPage.getContent());

        List<Long> lvProductIds = lvDTOs.stream().map(ProductDTO::getId).toList();

        // Get inventory summaries
        Map<Long, ProductInventorySummaryDTO> lvInventoryMap = mvInventoryRepository.getSummaryByProductIds(lvProductIds)
                        .stream()
                        .collect(Collectors.toMap(
                                ProductInventorySummaryDTO::getProductId,
                                Function.identity()
                        ));

        // Get active images
        Map<Long, FileStorage> lvImageMap = mvFileStorageRepository.findProductImageActive(lvProductIds)
                        .stream()
                        .collect(Collectors.toMap(
                                image -> image.getProduct().getId(),
                                Function.identity(),
                                (first, second) -> first
                        ));

        // Map data to DTO
        for (ProductDTO lvDto : lvDTOs) {
            ProductInventorySummaryDTO lvInventoryMdl = lvInventoryMap.get(lvDto.getId());
            if (lvInventoryMdl != null) {
                lvDto.setStockQty(lvInventoryMdl.getOnHandQty());
                lvDto.setSoldQty(lvInventoryMdl.getSoldQty());
                lvDto.setDefectiveQty(lvInventoryMdl.getDefectiveQty());
                lvDto.setReservedQty(lvInventoryMdl.getReservedQty());
                lvDto.setAvailableQty(lvInventoryMdl.getAvailableQty());
            }

            lvDto.setImageActive(FileUtils.getImageUrl(lvImageMap.get(lvDto.getId()), true));
        }

        return new PageImpl<>(lvDTOs,
                lvProductPage.getPageable(),
                lvProductPage.getTotalElements());
    }

    @Override
    public List<Product> findProductsIdAndProductName() {
        List<Product> products = new ArrayList<>();
        for (Object[] objects : mvEntityRepository.findIdAndName()) {
            products.add(new Product(Integer.parseInt(String.valueOf(objects[0])), String.valueOf(objects[1])));
        }
        return products;
    }

    @Override
    public ProductDTO findById(Long productId, boolean pThrowException) {
        Product lvEntity = super.findEntById(productId, pThrowException);

        ProductDescription lvDescription = findDescription(lvEntity.getId());
        List<ProductAttributeDTO> lvAttributeList = mvProductAttributeService.findAll(-1, -1, lvEntity.getId()).getContent();
        List<FileStorage> lvImages = mvFileStorageRepository.findProductImages(lvEntity.getId());
        List<ProductDetail> lvVariants = lvEntity.getProductVariantList();
        List<ProductVariantDTO> lvVariantDTOs = ProductVariantConvert.toDTOs(lvVariants);

        ProductDTO lvProductDto = ProductConvert.toDto(lvEntity);
        lvProductDto.setAttributes(lvAttributeList);
        lvProductDto.setImages(ProductImageDTO.toDTOs(lvImages));
        lvProductDto.setDescription(lvDescription != null ? lvDescription.getDescription() : "N/A");

        int stockQty = 0;
        int defectiveQty = 0;
        int reservedQty = 0;

        for (ProductVariantDTO lvVariantDto : lvVariantDTOs) {
            ProductPriceDTO lvPrice = mvProductPriceService.getPrices(lvVariantDto.getId());
            ProductInventoryDTO lvInventory = ProductInventoryConverter.toDto(productInventoryService.getByVariantId(lvVariantDto.getId()));

            int variantStockQty = lvInventory.getOnHandQuantity();
            int variantReservedQty = lvInventory.getReservedQuantity();
            int variantDefectiveQty = lvInventory.getDefectiveQuantity();

            lvVariantDto.setStorageQty(variantStockQty);
            //lvDto.setSoldQty(lvInventoryMdl.getSoldQty());
            lvVariantDto.setDefectiveQty(variantDefectiveQty);
            lvVariantDto.setReservedQty(variantReservedQty);
            lvVariantDto.setAvailableQty(variantStockQty - variantReservedQty - variantDefectiveQty);

            stockQty += variantStockQty;
            reservedQty += variantReservedQty;
            defectiveQty += variantDefectiveQty;

            lvVariantDto.setProductId(lvProductDto.getId());
            lvVariantDto.setPrice(lvPrice);
            lvVariantDto.setInventory(lvInventory);
        }

        lvProductDto.setStockQty(stockQty);
        lvProductDto.setReservedQty(reservedQty);
        lvProductDto.setDefectiveQty(defectiveQty);
        lvProductDto.setSoldQty(mvInventoryRepository.getSoldQtyByProduct(lvProductDto.getId()));
        lvProductDto.setVariants(lvVariantDTOs);

        return lvProductDto;
    }

    @Transactional
    @Override
    public ProductDTO create(ProductDTO pProduct) {
        try {
            Map<CATEGORY, Category> lvCategoryMap = mvCategoryService.findByIdsAsMap(Set.of(
                    pProduct.getBrand().getId(), pProduct.getProductType().getId(), pProduct.getUnit().getId()));
            Category lvBrand = lvCategoryMap.get(CATEGORY.BRAND);
            Category lvProductType = lvCategoryMap.get(CATEGORY.PRODUCT_TYPE);
            Category lvUnit = lvCategoryMap.get(CATEGORY.UNIT);

            Product lvProduct = new Product();
            lvProduct.setProductName(pProduct.getProductName());
            lvProduct.setProductCode(pProduct.getProductCode());
            lvProduct.setBrand(lvBrand);
            lvProduct.setProductType(lvProductType);
            lvProduct.setUnit(lvUnit);
            lvProduct.setReleaseDate(pProduct.getReleaseDate());
            lvProduct.setInternalNote(pProduct.getInternalNote());
            lvProduct.setReturnPolicy(pProduct.getReturnPolicy());
            lvProduct.setStatus(pProduct.getStatus());

            Product lvProductSaved = mvEntityRepository.save(lvProduct);

            //Create variants
            List<ProductVariantDTO> lvVariants = pProduct.getVariants();
            if (!CollectionUtils.isEmpty(lvVariants)) {
                mvProductVariantService.save(lvProductSaved.getId(), lvVariants);
            }

            //Create attributes
            List<ProductAttributeDTO> lvAttributes = pProduct.getAttributes();
            if (!CollectionUtils.isEmpty(lvAttributes)) {
                mvProductAttributeService.saveAll(lvProductSaved.getId(), lvAttributes);
            }

            //Create description
            if (!CoreUtils.isNullStr(pProduct.getDescription())) {
                mvProductDescriptionRepository.save(ProductDescription.builder()
                        .productId(lvProduct.getId())
                        .description(CoreUtils.trim(pProduct.getDescription()))
                        .build());
            }

            mvSystemLogService.writeLogCreate(ACTION.PRO_PRD_C, MasterObject.Product, "Thêm mới sản phẩm", lvProductSaved.getProductName());
            log.info("Insert product success! {}", lvProductSaved);
            return ProductConvert.toDto(lvProductSaved);
        } catch (RuntimeException ex) {
            throw new AppException(String.format(ErrorCode.CREATE_ERROR_OCCURRED.getDescription(), "product"), ex);
        }
    }

    @Transactional
    @Override
    public ProductDTO update(Long productId, ProductUpdateReq pRequest) {
        if (pRequest == null) {
            throw new BadRequestException("Product data cannot be null");
        }
        if (productId == null || productId <= 0) {
            throw new BadRequestException("Invalid product ID");
        }
        Optional<Supplier> lvSupplier = mvSupplierRepository.findById(pRequest.getSupplierId());

        //Current product
        Product lvProduct = super.findEntById(productId, true);

        ChangeLog changeLog = new ChangeLog(ObjectUtils.clone(lvProduct));

        //Changed-field
        lvProduct.setProductName(pRequest.getProductName());
        lvProduct.setReleaseDate(pRequest.getReleaseDate());
        lvProduct.setGender(pRequest.getGender());
        lvProduct.setInternalNote(pRequest.getInternalNote());
        lvProduct.setReturnPolicy(pRequest.getReturnPolicy());
        lvSupplier.ifPresent(lvProduct::setSupplier);

        //Update or New variant
        List<ProductUpdateReq.Variant> lvVariants = pRequest.getVariants();
        if (lvVariants != null) {
            for (ProductUpdateReq.Variant lvVariant : lvVariants) {
                ProductVariantDTO lvVariantDto = ProductUpdateReq.Variant.toDto(lvVariant);
                lvVariantDto.setProductId(lvProduct.getId());
                if (lvVariant.getId() != null) { //Update
                    mvProductVariantService.update(lvVariantDto, lvVariant.getId());
                    ProductInventory lvCurrentInventory = productInventoryService.getByVariantId(lvVariant.getId());
                    //If reorder level was changed?
                    if (lvCurrentInventory.getReorderLevel() - lvVariant.getReorderLevel() != 0) {
                        mvProductStockMovementService.createMovement(lvVariant.getId(), StockMovementType.ADJUSTMENT,
                                StockQuantityType.REORDER_LEVEL, lvVariant.getReorderLevel(), null,
                                lvVariant.getId(), "ReferenceId is variant id");
                    }
                } else { //New
                    mvProductVariantService.save(lvProduct.getId(), List.of(lvVariantDto));
                }
            }
        }

        //Delete variant
        List<Long> lvVariantDeletedIds = pRequest.getDeletedVariantIds();
        if (lvVariantDeletedIds != null) {
            for (Long variantId : lvVariantDeletedIds) {
                mvProductVariantService.delete(variantId);
            }
        }

        //Update or New attribute
        List<ProductUpdateReq.Attribute> lvAttributes = pRequest.getAttributes();
        if (lvAttributes != null) {
            for (ProductUpdateReq.Attribute lvAttribute : lvAttributes) {
                ProductAttributeDTO lvAttributeDto = ProductUpdateReq.Attribute.toDto(lvAttribute);
                lvAttributeDto.setProductId(lvProduct.getId());
                if (lvAttribute.getId() != null) { //Update
                    mvProductAttributeService.update(lvAttributeDto, lvAttribute.getId());
                } else { //New
                    mvProductAttributeService.save(lvAttributeDto);
                }
            }
        }

        //Delete attribute
        List<Long> lvAttributeDeletedIds = pRequest.getDeletedAttributeIds();
        if (lvAttributeDeletedIds != null) {
            for (Long attributeId : lvAttributeDeletedIds) {
                mvProductAttributeService.delete(attributeId);
            }
        }

        //Save changes
        Product lvUpdatedProduct = mvEntityRepository.save(lvProduct);
        mvProductDescriptionRepository.updateDescription(lvUpdatedProduct.getId(), CoreUtils.trim(pRequest.getDescription()));

        //Log
        changeLog.setNewObject(lvUpdatedProduct);
        changeLog.doAudit();

        String logTitle = "Cập nhật sản phẩm: " + lvUpdatedProduct.getProductName();

        mvProductHistoryService.save(changeLog.getLogChanges(), logTitle, lvUpdatedProduct.getId(), null, null);
        mvSystemLogService.writeLogUpdate(ACTION.PRO_PRD_U, MasterObject.Product, logTitle, changeLog);
        log.info("Update product success! productId={}", productId);

        return ProductConvert.toDto(lvUpdatedProduct);
    }

    @Transactional
    @Override
    public boolean delete(Long id) {
        try {
            Product lvProduct = this.findEntById(id, true);
            if (hasBusinessTransaction(lvProduct.getId())) {
                throw new DataInUseException(ErrorCode.ERROR_DATA_LOCKED.getDescription());
            }
            mvEntityRepository.softDelete(lvProduct.getId(), LocalDateTime.now(), SecurityUtils.getCurrentUser().getUsername());
            mvSystemLogService.writeLogDelete(ACTION.PRO_PRD_D, MasterObject.Product, "Xóa sản phẩm", lvProduct.getProductName());
            log.info("Delete product success! productId={}", id);
            return true;
        } catch (RuntimeException ex) {
            throw new AppException("Delete product fail! productId=" + id, ex);
        }
    }

    @Override
    public ProductDescription findDescription(Long pProductId) {
        return mvProductDescriptionRepository.findByProductId(pProductId);
    }

    @Override
    public String updateDescription(Long pProductId, String pDescription) {
        Product lvProduct = super.findEntById(pProductId, true);

        ProductDescription productDescription = findDescription(lvProduct.getId());
        if (productDescription != null) {
            productDescription.setDescription(pDescription);
            return mvProductDescriptionRepository.save(productDescription).getDescription();
        }

        return mvProductDescriptionRepository.save(ProductDescription.builder()
                .productId(lvProduct.getId())
                .description(pDescription).build()).getDescription();
    }

    @Override
    public String generateProductCode(Long pProductTypeId) {
        Category lvProductType = mvCategoryService.findEntById(pProductTypeId, true);
        return lvProductType.getCode() + (mvEntityRepository.countByProductType(pProductTypeId) + 1);
    }

    @Override
    public boolean hasBusinessTransaction(Long productId) {
        boolean hasOrderTransaction = mvEntityRepository.hasOrderTransaction(productId);
        boolean hasInventoryMovement = mvEntityRepository.hasInventoryMovement(productId);
        return hasOrderTransaction || hasInventoryMovement;
    }
}