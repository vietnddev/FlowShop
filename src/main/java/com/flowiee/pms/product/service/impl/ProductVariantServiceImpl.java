package com.flowiee.pms.product.service.impl;

import com.flowiee.pms.product.dto.*;
import com.flowiee.pms.product.entity.*;
import com.flowiee.pms.product.enums.ProductStatus;
import com.flowiee.pms.product.enums.StockMovementType;
import com.flowiee.pms.product.enums.StockQuantityType;
import com.flowiee.pms.product.repository.ProductInventoryRepository;
import com.flowiee.pms.product.repository.ProductVariantCriteriaRepository;
import com.flowiee.pms.product.service.*;
import com.flowiee.pms.shared.base.BaseService;
import com.flowiee.pms.shared.enums.*;
import com.flowiee.pms.shared.exception.AppException;
import com.flowiee.pms.shared.exception.BadRequestException;
import com.flowiee.pms.shared.exception.DataExistsException;
import com.flowiee.pms.shared.exception.DataInUseException;
import com.flowiee.pms.shared.jpa.JpaHints;
import com.flowiee.pms.shared.request.BaseParameter;
import com.flowiee.pms.shared.util.*;
import com.flowiee.pms.system.entity.Category;
import com.flowiee.pms.system.enums.CATEGORY;
import com.flowiee.pms.system.enums.ConfigCode;
import com.flowiee.pms.system.service.CategoryService;
import com.flowiee.pms.system.service.SystemLogService;
import com.flowiee.pms.media.entity.FileStorage;
import com.flowiee.pms.product.model.ProductVariantSearchRequest;
import com.flowiee.pms.shared.base.GenerateBarcodeService;
import com.flowiee.pms.product.repository.ProductDetailRepository;
import com.flowiee.pms.product.repository.ProductDetailTempRepository;
import com.flowiee.pms.product.mapper.ProductVariantConvert;
import com.google.zxing.WriterException;
import javax.persistence.EntityGraph;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.persistence.criteria.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProductVariantServiceImpl extends BaseService<ProductDetail, ProductVariantDTO, ProductDetailRepository>
        implements ProductVariantService {
    private final ProductVariantCriteriaRepository mvProductVariantCriteriaRepository;
    private final ProductGenerateQRCodeService mvProductGenerateQRCodeService;
    private final ProductDetailTempRepository mvProductVariantTempRepository;
    private final ProductStockMovementService mvProductStockMovementService;
    private final ProductInventoryRepository mvProductInventoryRepository;
    private final ProductInventoryService mvProductInventoryService;
    private final GenerateBarcodeService mvGenerateBarcodeService;
    private final ProductHistoryService mvProductHistoryService;
    private final ProductPriceService mvProductPriceService;
    private final ProductImageService mvProductImageService;
    private final SystemLogService mvSystemLogService;
    private final CategoryService mvCategoryService;
    private final ProductService mvProductService;
    private final ProductService productService;

    public ProductVariantServiceImpl(ProductDetailRepository pEntityRepository, ProductDetailTempRepository pProductVariantTempRepository,
                                     ProductGenerateQRCodeService pProductGenerateQRCodeService, ProductHistoryService pProductHistoryService,
                                     CategoryService pCategoryService, GenerateBarcodeService pGenerateBarcodeService,
                                     @Lazy ProductPriceService pProductPriceService, SystemLogService pSystemLogService,
                                     @Lazy ProductService pProductService, @Lazy ProductImageService pProductImageService,
                                     ProductService productService, ProductInventoryService pProductInventoryService,
                                     ProductVariantCriteriaRepository pProductVariantCriteriaRepository,
                                     ProductStockMovementService pProductStockMovementService,
                                     ProductInventoryRepository pProductInventoryRepository) {
        super(ProductDetail.class, ProductVariantDTO.class, pEntityRepository);
        this.mvProductVariantCriteriaRepository = pProductVariantCriteriaRepository;
        this.mvProductVariantTempRepository = pProductVariantTempRepository;
        this.mvProductGenerateQRCodeService = pProductGenerateQRCodeService;
        this.mvProductStockMovementService = pProductStockMovementService;
        this.mvProductInventoryRepository = pProductInventoryRepository;
        this.mvProductInventoryService = pProductInventoryService;
        this.mvGenerateBarcodeService = pGenerateBarcodeService;
        this.mvProductHistoryService = pProductHistoryService;
        this.mvProductImageService = pProductImageService;
        this.mvProductPriceService = pProductPriceService;
        this.mvSystemLogService = pSystemLogService;
        this.mvCategoryService = pCategoryService;
        this.mvProductService = pProductService;
        this.productService = productService;
    }

    @Override
    public List<ProductVariantDTO>find(BaseParameter pParam) {
        return this.findAll(ProductVariantSearchRequest.builder().build()).getContent();
    }

    @Override
    public Page<ProductVariantDTO> findAll(ProductVariantSearchRequest pRequest) {
        Pageable lvPageable = getPageable(pRequest.getPageNum(), pRequest.getPageSize(), Sort.by("variantName").ascending());

        Page<ProductDetail> lvProductVariantPage = mvProductVariantCriteriaRepository.findAll(pRequest, lvPageable);
        List<ProductDetail> lvProductVariants = lvProductVariantPage.getContent();
        List<ProductVariantDTO> lvProductVariantDTOs = super.convertDTOs(lvProductVariants);

        List<Long> lvProductVariantIds = lvProductVariants.stream().map(ProductDetail::getId).toList();

        Map<Long, FileStorage> lvImageActiveList = mvProductImageService.getImageActiveOfProductVariants(lvProductVariantIds);
        Map<Long, ProductPriceDTO> lvPriceMap = mvProductPriceService.getPrices(lvProductVariantIds);
        Map<Long, ProductInventory> lvInventoryMap = mvProductInventoryRepository.findByVariantIds(lvProductVariantIds)
                .stream()
                .collect(Collectors.toMap(inventory -> inventory.getVariant().getId(), Function.identity()));

        lvProductVariantDTOs.forEach(dto -> {
            dto.setPrice(lvPriceMap.getOrDefault(dto.getId(), new ProductPriceDTO()));

            ProductInventoryDTO lvInventoryDTO = ProductInventoryDTO.toDto(lvInventoryMap.get(dto.getId()));
            dto.setStorageQty(lvInventoryDTO.getOnHandQuantity());
            //dto.setSoldQty(lvInventoryMdl.getSoldQty());
            dto.setDefectiveQty(lvInventoryDTO.getDefectiveQuantity());
            dto.setReservedQty(lvInventoryDTO.getReservedQuantity());
            dto.setAvailableQty(dto.getStorageQty() - dto.getReservedQty() - dto.getDefectiveQty());

            String lvImageUrl = FileUtils.getImageUrl(lvImageActiveList.get(dto.getId()), true);
            dto.setImageSrc(lvImageUrl != null ? lvImageUrl : EndPoint.URL_MEDIA_DEFAULT_PRODUCT.getValue());
        });

        return new PageImpl<>(lvProductVariantDTOs, lvPageable, lvProductVariantPage.getTotalElements());
    }

    private QueryBuilder<ProductDetail> buildSearchQuery(ProductVariantSearchRequest pRequest) {
        QueryBuilder<ProductDetail> lvQueryBuilder = createQueryBuilder(ProductDetail.class)
                .addLike("variantCode", pRequest.getTxtSearch())
                .addLike("variantName", pRequest.getTxtSearch())
                .addEqual("product.id", pRequest.getProductId())
                .addEqual("product.brand.id", pRequest.getBrandId())
                .addEqual("color.id", pRequest.getColorId())
                .addEqual("size.id", pRequest.getSizeId())
                .addEqual("fabricType.id", pRequest.getFabricTypeId());
        if (pRequest.getAvailableForSales() != null) {
            lvQueryBuilder.addPredicate(cb -> {
                //storageQty - defectiveQty
                Expression<Integer> availableQty = cb.diff(
                        lvQueryBuilder.getRoot().get("storageQty"),
                        lvQueryBuilder.getRoot().get("defectiveQty")
                );
                return Boolean.TRUE.equals(pRequest.getAvailableForSales())
                        ? cb.greaterThan(availableQty, 0)
                        : cb.lessThan(availableQty, 1);
            });
        }
        return lvQueryBuilder;
    }

    private EntityGraph<ProductDetail> buildEntityGraph() {
        EntityGraph<ProductDetail> lvEntityGraph = mvEntityManager.createEntityGraph(ProductDetail.class);
        lvEntityGraph.addSubgraph("product").addAttributeNodes("productType", "unit", "brand");
        lvEntityGraph.addSubgraph("color");
        lvEntityGraph.addSubgraph("size");
        lvEntityGraph.addSubgraph("fabricType");
        lvEntityGraph.addSubgraph("priceList");
        return lvEntityGraph;
    }

    private List<ProductDetail> executeQuery(QueryBuilder<ProductDetail> pQueryBuilder, EntityGraph<ProductDetail> pEntityGraph, Pageable pPageable) {
        return pQueryBuilder.build(pPageable)
                .setHint(JpaHints.FETCH_GRAPH, pEntityGraph)
                .getResultList();
    }

    @Override
    public ProductVariantDTO findById(Long pProductVariantId, boolean pThrowException) {
        ProductDetail lvEntity = super.findEntById(pProductVariantId, pThrowException);
        ProductVariantDTO lvDto = super.convertDTO(lvEntity);

        List<ProductPrice> lvProductPrice = new ArrayList<>();
        if (lvEntity.getPriceList() != null) {
            for (ProductPrice price : lvEntity.getPriceList()) {
                if (ProductPrice.STATE_ACTIVE.equals(price.getState()))
                    lvProductPrice.add(price);
            }
        }

        lvDto.setPrice(mvProductPriceService.getPrices(pProductVariantId));

        ProductInventory lvInventory = lvEntity.getProductInventory();
        lvDto.setStorageQty(lvInventory.getOnHandQuantity());
        //lvDto.setSoldQty(lvInventoryMdl.getSoldQty());
        lvDto.setDefectiveQty(lvInventory.getDefectiveQuantity());
        lvDto.setReservedQty(lvInventory.getReservedQuantity());
        lvDto.setAvailableQty(lvDto.getStorageQty() - lvDto.getReservedQty() - lvDto.getDefectiveQty());


        return lvDto;
    }

    @Override
    public ProductDetail findEntById(Long pId, boolean throwException) {
        return super.findEntById(pId, throwException);
    }

    @Transactional
    @Override
    public List<ProductVariantDTO> save(Long pProductId, List<ProductVariantDTO> pVariantDTOs) {
        List<ProductVariantDTO> lvProductVariantSavedList = new ArrayList<>();
        if (pProductId == null || pProductId <= 0 || CollectionUtils.isEmpty(pVariantDTOs)) {
            return lvProductVariantSavedList;
        }

        Product lvProduct = productService.findEntById(pProductId, true);
        for (ProductVariantDTO lvVariant : pVariantDTOs) {
            ProductPriceDTO lvPrice = lvVariant.getPrice();

            lvVariant.setProductId(lvProduct.getId());
            lvVariant.setColorId(lvVariant.getColor().getId());
            lvVariant.setSizeId(lvVariant.getSize().getId());
            lvVariant.setFabricTypeId(lvVariant.getFabricType().getId());
            lvVariant.setVariantName(lvProduct.getProductName());
            lvVariant.setDefectiveQty(0);
            lvVariant.setNote("");
            lvVariant.setPrice(ProductPriceDTO.builder()
                    .retailPrice(lvPrice.getRetailPrice())
                    .wholesalePrice(lvPrice.getWholesalePrice())
                    .costPrice(lvPrice.getCostPrice())
                    .build());
            lvVariant.setStatus(ProductStatus.INA);

            lvProductVariantSavedList.add(this.save(lvVariant));
        }

        return lvProductVariantSavedList;
    }

    @Transactional
    @Override
    public ProductVariantDTO save(ProductVariantDTO pDto) {
        try {
            ProductDetail lvProductVariantSaved = mvEntityRepository.save(buildEntity(pDto));

            //Inventory
            ProductInventory lvProductInventory = mvProductInventoryService.initializeInventory(lvProductVariantSaved);
            Integer openingQty = pDto.getStorageQty();
            if (openingQty != null && openingQty > 0) {
                mvProductStockMovementService.createMovement(
                        lvProductVariantSaved.getId(),
                        StockMovementType.OPENING_STOCK,
                        StockQuantityType.ON_HAND,
                        openingQty,
                        "product_detail",
                        lvProductVariantSaved.getId(),
                        "Initial stock when creating product variant",
                        SecurityUtils.getCurrentUser().getId()
                );
            }

            Integer reorderLevel = pDto.getReorderLevel();
            if (reorderLevel != null && reorderLevel > 0) {
                mvProductStockMovementService.createMovement(
                        lvProductVariantSaved.getId(),
                        StockMovementType.OPENING_STOCK,
                        StockQuantityType.REORDER_LEVEL,
                        reorderLevel,
                        "product_detail",
                        lvProductVariantSaved.getId(),
                        "Initial reorder level when creating product variant",
                        SecurityUtils.getCurrentUser().getId()
                );
            }

            ProductPriceDTO lvProductPriceDTO = pDto.getPrice();
            lvProductPriceDTO.setProductVariantId(lvProductVariantSaved.getId());
            mvProductPriceService.create(lvProductPriceDTO);

            //Make it async in next version
            try {
                mvProductGenerateQRCodeService.generateProductVariantQRCode(lvProductVariantSaved.getId());
            } catch (IOException | WriterException e ) {
                log.error(String.format("Can't generate QR Code for Product %s", lvProductVariantSaved.getVariantCode()), e);
            }

            //Make it async in next version
            try {
                mvGenerateBarcodeService.generateBarcode(lvProductVariantSaved.getId());
            } catch (IOException | WriterException e ) {
                log.error(String.format("Can't generate Barcode for Product %s", lvProductVariantSaved.getVariantCode()), e);
            }

            mvSystemLogService.writeLogCreate(ACTION.PRO_PRD_U, MasterObject.ProductVariant, "Thêm mới biến thể sản phẩm", lvProductVariantSaved.toStringInsert());
            log.info("Insert productVariant success! {}", lvProductVariantSaved);

            return ProductVariantConvert.toDto(lvProductVariantSaved);
        } catch (RuntimeException ex) {
            throw new AppException(ex.getMessage(), ex);
        }
    }

    private ProductDetail buildEntity(ProductVariantDTO pDto) {
        Product lvProduct = mvProductService.findEntById(pDto.getProductId(), true);

        Map<CATEGORY, Category> lvCategoryMap = mvCategoryService.findByIdsAsMap(Set.of(pDto.getColorId(),
                pDto.getSizeId(), pDto.getFabricTypeId()));
        Category lvColor = lvCategoryMap.get(CATEGORY.COLOR);
        Category lvSize = lvCategoryMap.get(CATEGORY.SIZE);
        Category lvFabricType = lvCategoryMap.get(CATEGORY.FABRIC_TYPE);

        String lvSku = CoreUtils.trim(pDto.getSku());
        String lvBarcode = CoreUtils.trim(pDto.getBarcode());

        if (checkVariantExisted(lvProduct.getId(), lvColor.getId(), lvSize.getId(), lvFabricType.getId())) {
            throw new DataExistsException("This product variant already exists!");
        }

        return ProductDetail.builder()
                .product(lvProduct)
                .color(lvColor)
                .size(lvSize)
                .fabricType(lvFabricType)
                .variantCode(genProductCode(pDto.getVariantCode()))
                .variantName(pDto.getVariantName())
                .weight(pDto.getWeight())
                .note(pDto.getNote())
                .status(ProductStatus.ACT)
                .sku(CoreUtils.isNullStr(lvSku) ? generateSKUCode(lvProduct, lvColor, lvSize, lvFabricType) :  lvSku)
                .barcode(CoreUtils.isNullStr(lvBarcode) ? generateRandomBarcode() : lvBarcode)
                .build();
    }

    @Transactional
    @Override
    public ProductVariantDTO update(ProductVariantDTO pDto, Long productVariantId) {
        ProductDetail lvVariant = super.findEntById(productVariantId, true);
        try {
            ChangeLog changeLog = new ChangeLog(ObjectUtils.clone(lvVariant));

            lvVariant.setVariantName(pDto.getVariantName());
            lvVariant.setWeight(pDto.getWeight());
            lvVariant.setNote(pDto.getNote());
            ProductDetail lvProductVariantUpdated = mvEntityRepository.save(lvVariant);

            changeLog.setNewObject(lvProductVariantUpdated);
            changeLog.doAudit();

            mvProductPriceService.updatePrice(lvProductVariantUpdated.getId(), pDto.getPrice());

            //Log
            String logTitle = "Cập nhật thông tin sản phẩm: " + lvProductVariantUpdated.getVariantName();
            mvProductHistoryService.save(changeLog.getLogChanges(), logTitle, lvProductVariantUpdated.getProduct().getId(), lvProductVariantUpdated.getId(), null);
            mvSystemLogService.writeLogUpdate(ACTION.PRO_PRD_U, MasterObject.ProductVariant, logTitle, changeLog.getOldValues(), changeLog.getNewValues());
            log.info("Update productVariant success! {}", lvProductVariantUpdated);

            return ProductVariantConvert.toDto(lvProductVariantUpdated);
        } catch (Exception e) {
            throw new AppException("Update productVariant fail! " + pDto.toString(), e);
        }
    }

    @Transactional
    @Override
    public boolean delete(Long productVariantId) {
        ProductDetail productDetailToDelete = super.findEntById(productVariantId, true);

        //Validate here...

        try {
            //Begin 2026/03/28 Replace hard delete by soft delete
            //mvEntityRepository.deleteById(productVariantId);
            mvEntityRepository.softDelete(productVariantId, LocalDateTime.now(), String.valueOf(SecurityUtils.getCurrentUser().getId()));
            //End 2026/03/28
        } catch (DataIntegrityViolationException ex) {
            throw new DataInUseException("Data in use!", ex);
        } catch (DataAccessException ex) {
            throw new AppException("Database error", ex);
        }

        mvSystemLogService.writeLogDelete(ACTION.PRO_PRD_U, MasterObject.ProductVariant, "Xóa biến thể sản phẩm", productDetailToDelete.getVariantName());
        log.info("Delete productVariant success! {}", productDetailToDelete);

        return true;
    }

    @Override
    public boolean checkVariantExisted(long productId, long colorId, long sizeId, long fabricTypeId) {
        ProductDetail productDetail = mvEntityRepository.findByColorAndSize(productId, colorId, sizeId, fabricTypeId);
        return ObjectUtils.isNotEmpty(productDetail);
    }

    @Override
    public List<ProductVariantTempDTO> findStorageHistoryByProductId(Long productId) {
        List<ProductVariantExim> storageHistory = mvProductVariantTempRepository.findByProductId(productId);
        List<ProductVariantTempDTO> storageHistoryDTOs = ProductVariantTempDTO.convertToDTOs(storageHistory);
        if (ObjectUtils.isEmpty(storageHistoryDTOs)) {
            return List.of();
        }
        for (ProductVariantTempDTO tempDTO : storageHistoryDTOs) {
            String staff = "";
            String actionLabel = "";
            String changeQty = "";
            String branchName = "";
            if (tempDTO.getQuantity() > 0) {
                changeQty = "+/- " + tempDTO.getQuantity();
            }
//            if (tempDTO.getTicketImport() != null) {
//                staff = tempDTO.getTicketImport().getImporter();
//                for (TicketImportAction importAction : TicketImportAction.values()) {
//                    if (importAction.name().equals(tempDTO.getAction()) ) {
//                        actionLabel = importAction.getLabel();
//                        break;
//                    }
//                }
//            }
//            if (tempDTO.getTicketExport() != null) {
//                staff = tempDTO.getTicketExport().getExporter();
//                for (TicketExportAction exportAction : TicketExportAction.values()) {
//                    if (exportAction.name().equals(tempDTO.getAction()) ) {
//                        actionLabel = exportAction.getLabel();
//                        break;
//                    }
//                }
//            }
            tempDTO.setStaff(staff);
            tempDTO.setAction(actionLabel);
            tempDTO.setChangeQty(changeQty);
            tempDTO.setStorageQty(tempDTO.getStorageQty());
            tempDTO.setBranchName(branchName);
        }
        return storageHistoryDTOs;
    }

    @Override
    public List<ProductVariantTempDTO> findStorageHistoryByVariantId(Long productVariantId) {
        List<ProductVariantExim> storageHistory = mvProductVariantTempRepository.findByProductVariantId(productVariantId);
        List<ProductVariantTempDTO> storageHistoryDTOs = ProductVariantTempDTO.convertToDTOs(storageHistory);
        if (ObjectUtils.isEmpty(storageHistoryDTOs)) {
            return List.of();
        }
        for (ProductVariantTempDTO tempDTO : storageHistoryDTOs) {
            String staff = "";
            String actionLabel = "";
            String changeQty = "";
            String branchName = "";
            if (tempDTO.getQuantity() > 0) {
                changeQty = "+/- " + tempDTO.getQuantity();
            }
//            if (tempDTO.getTicketImport() != null) {
//                staff = tempDTO.getTicketImport().getImporter();
//                for (TicketImportAction importAction : TicketImportAction.values()) {
//                    if (importAction.name().equals(tempDTO.getAction()) ) {
//                        actionLabel = importAction.getLabel();
//                        break;
//                    }
//                }
//            }
//            if (tempDTO.getTicketExport() != null) {
//                staff = tempDTO.getTicketExport().getExporter();
//                for (TicketExportAction exportAction : TicketExportAction.values()) {
//                    if (exportAction.name().equals(tempDTO.getAction()) ) {
//                        actionLabel = exportAction.getLabel();
//                        break;
//                    }
//                }
//            }
            tempDTO.setStaff(staff);
            tempDTO.setAction(actionLabel);
            tempDTO.setChangeQty(changeQty);
            tempDTO.setStorageQty(tempDTO.getStorageQty());
            tempDTO.setBranchName(branchName);
        }
        return storageHistoryDTOs;
    }

    @Override
    public void updateDefectiveQuantity(Long pProductVariantId, Integer pQuantity, String pUpdateType) {

    }

    @Override
    public void updateStatus(Long pProductVariantId, ProductStatus pStatus) {
        ProductDetail lvProductVariant = super.findEntById(pProductVariantId, true);
        lvProductVariant.setStatus(pStatus);
        mvEntityRepository.save(lvProductVariant);
    }

    @Override
    public List<ProductVariantDTO> getProductsOutOfStock() {
        List<ProductDetail> productVariants = mvEntityRepository.findProductsOutOfStock();
        return ProductVariantConvert.toDTOs(productVariants);
    }

    private String genProductCode(String defaultCode) {
        if (CoreUtils.isNullStr(defaultCode))
        {
            return CommonUtils.now("yyyyMMddHHmmssSSS");
        }
        return defaultCode;
    }

    private void vldPrice(BigDecimal lvRetailPrice, BigDecimal lvRetailPriceDiscount,
                          BigDecimal lvWholesalePrice, BigDecimal lvWholesalePriceDiscount,
                          BigDecimal lvPurchasePrice, BigDecimal lvCostPrice)
    {
        if (lvRetailPrice                   == null || lvRetailPrice.doubleValue()            < 0
                || lvRetailPriceDiscount    == null || lvRetailPriceDiscount.doubleValue()    < 0
                || lvWholesalePrice         == null || lvWholesalePrice.doubleValue()         < 0
                || lvWholesalePriceDiscount == null || lvWholesalePriceDiscount.doubleValue() < 0
                || lvPurchasePrice          == null || lvPurchasePrice.doubleValue()          < 0
                || lvCostPrice              == null || lvCostPrice.doubleValue()              < 0)
        {
            throw new BadRequestException("Price must greater than zero!");
        }

        if (!SysConfigUtils.isYesOption(ConfigCode.allowSellPriceLessThanCostPrice))
        {
            double sellingPrice = Math.min(lvRetailPriceDiscount.doubleValue(), lvWholesalePriceDiscount.doubleValue());
            double costPrice = Math.min(lvPurchasePrice.doubleValue(), lvCostPrice.doubleValue());
            if (sellingPrice < costPrice)
            {
                throw new BadRequestException("Selling price must greater than cost price!");
            }
        }
    }

    private String generateSKUCode(Product pProduct, Category pColor, Category pSize, Category pFabricType) {
        return String.join("-", pProduct.getProductCode(), pColor.getCode(), pSize.getCode(), pFabricType.getCode());
    }

    private String generateRandomBarcode() {
        return UUID.randomUUID().toString();
    }
}