package com.flowiee.pms.supplier.controller;

import com.flowiee.pms.shared.base.BaseController;
import com.flowiee.pms.shared.constant.Constants;
import com.flowiee.pms.shared.exception.AppException;
import com.flowiee.pms.shared.response.AppResponse;
import com.flowiee.pms.supplier.dto.SupplierDTO;
import com.flowiee.pms.supplier.service.SupplierService;
import com.flowiee.pms.shared.enums.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${app.api.prefix}/supplier")
@Tag(name = "Material API", description = "Quản lý nhà cung cấp")
@RequiredArgsConstructor
public class SupplierController extends BaseController {
    private final SupplierService mvSupplierService;

    @Operation(summary = "Find all nhà cung cấp")
    @GetMapping("/all")
    @PreAuthorize("@vldModuleSales.readSupplier(true)")
    public AppResponse<List<SupplierDTO>> findAll(@RequestParam(value = "pageSize", required = false, defaultValue = Constants.DEFAULT_PSIZE) Integer pageSize,
                                                  @RequestParam(value = "pageNum", required = false, defaultValue = Constants.DEFAULT_PNUM) Integer pageNum) {
        try {
            Page<SupplierDTO> suppliers = mvSupplierService.findAll(pageSize, pageNum - 1, null);
            return AppResponse.paged(suppliers);
        } catch (RuntimeException ex) {
            throw new AppException(String.format(ErrorCode.SEARCH_ERROR_OCCURRED.getDescription(), "supplier"), ex);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("@vldModuleSales.readSupplier(true)")
    public AppResponse<SupplierDTO> findById(@PathVariable("id") Long supplierId) {
        return AppResponse.success(mvSupplierService.findDtoById(supplierId, true));
    }

    @Operation(summary = "Thêm mới nhà cung cấp")
    @PostMapping("/create")
    @PreAuthorize("@vldModuleSales.insertSupplier(true)")
    public AppResponse<SupplierDTO> createNewSupplier(@RequestBody SupplierDTO supplier) {
        return AppResponse.success(mvSupplierService.save(supplier));
    }

    @Operation(summary = "Cập nhật nhà cung cấp")
    @PutMapping("/update/{id}")
    @PreAuthorize("@vldModuleSales.updateSupplier(true)")
    public AppResponse<SupplierDTO> updateSupplier(@RequestBody SupplierDTO supplier, @PathVariable("id") Long supplierId) {
        return AppResponse.success(mvSupplierService.update(supplier, supplierId));
    }

    @Operation(summary = "Xóa nhà cung cấp")
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("@vldModuleSales.deleteSupplier(true)")
    public AppResponse<String> deleteSupplier(@PathVariable("id") Long supplierId) {
        return AppResponse.success("Success: " + mvSupplierService.delete(supplierId));
    }
}