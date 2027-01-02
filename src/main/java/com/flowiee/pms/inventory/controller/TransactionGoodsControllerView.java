package com.flowiee.pms.inventory.controller;

import com.flowiee.pms.shared.base.BaseController;
import com.flowiee.pms.shared.enums.Pages;
import com.flowiee.pms.shared.exception.ResourceNotFoundException;
import com.flowiee.pms.inventory.dto.TransactionGoodsDTO;
import com.flowiee.pms.inventory.enums.TransactionGoodsStatus;
import com.flowiee.pms.inventory.enums.TransactionGoodsType;
import com.flowiee.pms.inventory.service.TransactionGoodsService;
import com.flowiee.pms.supplier.dto.SupplierDTO;
import com.flowiee.pms.supplier.service.SupplierService;
import com.flowiee.pms.system.dto.AccountDTO;
import com.flowiee.pms.system.enums.CATEGORY;
import com.flowiee.pms.system.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/stg/transaction-goods")
@RequiredArgsConstructor
public class TransactionGoodsControllerView extends BaseController {
    private final TransactionGoodsService transactionGoodsService;
    private final SupplierService supplierService;
    private final AccountService accountService;

    @GetMapping("/{tranType}")//tranType is `import` or `export`
    @PreAuthorize("@vldModuleSales.importGoods(true)")
    public ModelAndView displayImportTransactions(@PathVariable("tranType") String pTranType) {
        TransactionGoodsType lvTranType;
        try {
            lvTranType = TransactionGoodsType.fromStr(pTranType);
        } catch (IllegalArgumentException e) {
            throw new ResourceNotFoundException("Transaction type invalid!", null, null, true);
        }

        Pages lvPage = switch (lvTranType) {
            case IMPORT, EXPORT -> Pages.STG_TRANS_GOODS;
        };

        ModelAndView modelAndView = baseView(new ModelAndView(lvPage.getTemplate()));
        modelAndView.addObject("thTransactionType", lvTranType.name().toLowerCase());

        return modelAndView;
    }

    @GetMapping
    @PreAuthorize("@vldModuleSales.importGoods(true)")
    public ModelAndView allTransactionGoods() {
        setupSearchTool(true, List.of());
        return baseView(new ModelAndView(Pages.STG_TRANS_GOODS.getTemplate()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@vldModuleSales.importGoods(true)")
    public ModelAndView displayImportTransactionDetail(@PathVariable("id") Long pTranId) {
        TransactionGoodsDTO lvTransactionGoods = transactionGoodsService.findDtoById(pTranId, false);
        if (lvTransactionGoods == null) {
            throw new ResourceNotFoundException("Transaction goods invalid!", null, null, true);
        }

        ModelAndView modelAndView = new ModelAndView(Pages.STG_TRANS_GOODS_DETAIL.getTemplate());

        List<SupplierDTO> suppliers = supplierService.findAll(-1, -1, List.of()).getContent();
        List<AccountDTO> staffs = accountService.find();
        List<TransactionGoodsStatus> statuses = List.of(TransactionGoodsStatus.values());

        modelAndView.addObject("thTransactionGoods", lvTransactionGoods);
        modelAndView.addObject("thSuppliers", suppliers);
        modelAndView.addObject("thStaffs", staffs);
        modelAndView.addObject("thStatus", statuses);

        return baseView(modelAndView);
    }
}