$(document).ready(function () {
    createListener();
});

function createListener() {
    $(document).on('click', 'button[name="btnViewProductHistory"]', function () {
        let lvProductId = Number($(this).attr("productId"));
        $("#history-tabs-infoChangesTab").attr("productId", lvProductId);
        $("#history-tabs-storageTransactionTab").attr("productId", lvProductId);
        $("#tableProductHistory").empty();
        $("#storageHistoryTbl").empty();
        loadHistoryOfProduct(lvProductId);
    });

    $('#history-tabs-infoChangesTab').on('click', function () {
        let productId = $(this).attr("productId");
        loadHistoryOfProduct(productId);
    })

    $('#history-tabs-storageTransactionTab').on('click', function () {
        let productId = $(this).attr("productId");
        loadStorageTransactionHistory(productId);
    })
}

function loadStorageTransactionHistory(productId) {
    let apiURL = mvHostURLCallApi + "/product/" + productId + "/storage-transaction";
    let lvStorageTransactionTbl = $("#storageHistoryTbl");
    lvStorageTransactionTbl.empty();
    $.get(apiURL, function (response) {
        if (response.status === "OK") {
            $.each(response.data, function (index, d) {
                lvStorageTransactionTbl.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${d.createdAt}</td>
                        <td>${d.staff}</td>
                        <td>${d.action}</td>
                        <td>${d.variantCode}</td>
                        <td>${d.changeQty}</td>
                        <td>${d.storageQty}</td>
                        <td></td>
                        <td></td>
                    </tr>
                `);
            });
        }
    });
}