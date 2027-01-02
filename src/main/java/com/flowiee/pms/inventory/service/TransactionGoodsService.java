package com.flowiee.pms.inventory.service;

import com.flowiee.pms.inventory.dto.TransactionGoodsDTO;
import com.flowiee.pms.inventory.dto.TransactionGoodsItemDTO;
import com.flowiee.pms.inventory.entity.TransactionGoods;
import com.flowiee.pms.inventory.entity.TransactionGoodsItem;
import com.flowiee.pms.inventory.enums.TransactionGoodsType;
import com.flowiee.pms.inventory.model.TransactionGoodsReq;
import com.flowiee.pms.media.entity.FileStorage;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TransactionGoodsService {
    Page<TransactionGoodsDTO> getTransactionGoods(TransactionGoodsReq pReq);

    //Bases
    Page<TransactionGoodsDTO> getTransactionGoods(TransactionGoodsType pTranType, TransactionGoodsReq pReq);

    TransactionGoods findEntById(Long pId, boolean pThrowException);

    TransactionGoodsDTO findDtoById(Long pId, boolean pThrowException);

    //Import transactions
    TransactionGoodsDTO createImportTransaction(TransactionGoodsDTO pTransactionGoodsDto) throws Exception;

    TransactionGoodsDTO updateImportTransaction(TransactionGoodsDTO pTransactionGoodsDto, Long pTranId);

    String deleteImportTransaction(Long pTranId);

    void restockReturnedItems(Long pStorageId, String pOrderCode);

    //Export transactions
    TransactionGoodsDTO createExportTransaction(TransactionGoodsDTO pTransactionGoodsDto);

    TransactionGoodsDTO updateExportTransaction(TransactionGoodsDTO pTransactionGoodsDto, Long pTranId);

    String generateItemsByOrderCode(Long pTranId, String pOrderCode);

    String deleteExportTransaction(Long pTranId);

    //Joins
    List<TransactionGoodsItemDTO> getItems(Long pTranId);

    List<TransactionGoodsItem> addItems(Long pTranId, TransactionGoodsReq pReq);

    List<FileStorage> getUploadedImages(Long pTranId);
}