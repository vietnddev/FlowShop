function addVariantRow(data = null) {
    let row = $('<tr>');

    let colorSelect = buildCategorySelect(colorCategories, 'variant-color');
    let sizeSelect = buildCategorySelect(sizeCategories, 'variant-size');
    let fabricTypeSelect = buildCategorySelect(fabricTypeCategories, 'variant-fabric-type');

    // Color
    row.append($('<td>').append(colorSelect));

    // Size
    row.append($('<td>').append(sizeSelect));

    // Fabric Type
    row.append($('<td>').append(fabricTypeSelect));

    // SKU
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm variant-sku" placeholder="SKU">`
    ));

    // Barcode
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm variant-barcode" placeholder="Barcode">`
    ));

    // Price
    row.append($('<td>').append(
        `<div class="input-group input-group-sm">
                    <div class="input-group-prepend">
                        <span class="input-group-text">$</span>
                    </div>
                    <input type="number" class="form-control variant-price edit-mode-field" value="0.00" min="0" step="0.01">
                </div>`
    ));

    // Opening Stock
    row.append($('<td>').append(
        `<input type="number" class="form-control form-control-sm variant-opening-stock" value="0" min="0">`
    ));

    // Reorder Level
    row.append($('<td>').append(
        `<input type="number" class="form-control form-control-sm variant-reorder-level edit-mode-field" value="20" min="0">`
    ));

    // Status
    row.append($('<td class="text-center">').append(
        `<input type="checkbox" class="variant-status" checked>`
    ));

    // Remove
    row.append($('<td class="text-center variant-action-column">').append(
        `<button type="button" class="btn btn-sm btn-outline-danger btn-remove-variant edit-mode-action" title="Remove variant">
                    <i class="fas fa-trash" aria-hidden="true"></i>
                </button>`
    ));

    // Fill data when editing/viewing
    if (data) {
        row.find('.variant-color').html(`<option value="${data.color.id}">${data.color.name}</option>`);
        row.find('.variant-size').html(`<option value="${data.size.id}">${data.size.name}</option>`);
        row.find('.variant-fabric-type').html(`<option value="${data.fabricType.id}">${data.fabricType.name}</option>`);
        row.find('.variant-sku').val(data.sku);
        row.find('.variant-barcode').val(data.barcode);
        row.find('.variant-price').val(data.price.retailPrice);
        row.find('.variant-opening-stock').val(data.inventory.onHandQuantity);
        row.find('.variant-reorder-level').val(data.inventory.reorderLevel);
        row.find('.variant-status').prop('checked', data.status === true || data.status === 'ACT');
        row.find('.btn-remove-variant').attr("variantId", data.id);
    }

    $('#variantTableBody').append(row);

    return row;
}

function addAttributeRow(data = null) {
    let row = $('<tr>');

    // Name
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm attribute-name edit-mode-field" placeholder="Name">`
    ));

    // Value
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm attribute-value edit-mode-field" placeholder="Value">`
    ));

    // Note
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm attribute-note edit-mode-field" placeholder="Note">`
    ));

    // Sort
    row.append($('<td>').append(
        `<input type="number" class="form-control form-control-sm attribute-sort edit-mode-field" value="0" min="0">`
    ));

    // Remove
    row.append($('<td class="text-center attribute-action-column">').append(
        `<button type="button" class="btn btn-sm btn-outline-danger btn-remove-attribute edit-mode-action" title="Remove attribute">
                    <i class="fas fa-trash" aria-hidden="true"></i>
                </button>`
    ));

    // Fill data
    if (data) {
        row.find('.attribute-name').val(data.attributeName || '');
        row.find('.attribute-value').val(data.attributeValue || '');
        row.find('.attribute-note').val(data.note || '');
        row.find('.attribute-sort').val(data.sort ?? 0);
        row.find('.btn-remove-attribute').attr("attributeId", data.id);
    }

    $('#attributeTableBody').append(row);

    return row;
}

function collectVariantList() {
    let variants = [];
    let keys = [];

    $('#variantTableBody tr').each(function () {
        let row = $(this);

        let id = row.find('.btn-remove-variant').attr("variantId");
        let colorId = row.find('.variant-color').val();
        let sizeId = row.find('.variant-size').val();
        let fabricTypeId = row.find('.variant-fabric-type').val();

        let sku = row.find('.variant-sku').val().trim();
        let barcode = row.find('.variant-barcode').val().trim();

        let retailPrice = parseFloat(row.find('.variant-price').val()) || 0;
        let openingStock = parseInt(row.find('.variant-opening-stock').val()) || 0;
        let reorderLevel = parseInt(row.find('.variant-reorder-level').val()) || 0;

        let status = row.find('.variant-status').is(':checked') ? 'ACT' : 'INA';

        // Validate required fields
        if (!colorId || !sizeId || !fabricTypeId) {
            alert('Please select Color, Size and Fabric Type!');
            variants = null;
            return false;
        }

        // Check duplicate variant
        let key = colorId + '-' + sizeId + '-' + fabricTypeId;

        if (keys.includes(key)) {
            alert('Duplicate variant found!');
            variants = null;
            return false;
        }

        keys.push(key);

        // Add variant to list
        variants.push({
            id: id,
            color: {
                id: Number(colorId)
            },
            colorId: Number(colorId),
            size: {
                id: Number(sizeId)
            },
            sizeId: Number(sizeId),
            fabricType: {
                id: Number(fabricTypeId)
            },
            fabricTypeId: Number(fabricTypeId),
            sku: sku,
            barcode: barcode,
            price: {
                retailPrice: retailPrice,
                wholesalePrice: retailPrice,
                costPrice: 0
            },
            retailPrice: retailPrice,
            wholesalePrice: retailPrice,
            costPrice: retailPrice,
            storageQty: openingStock,
            reorderLevel: reorderLevel,
            status: status
        });
    });

    return variants;
}

function collectAttributeList() {
    let attributes = [];
    let keys = [];

    $('#attributeTableBody tr').each(function () {
        let row = $(this);

        let id = row.find('.btn-remove-attribute').attr("attributeId");
        let name = row.find('.attribute-name').val().trim();
        let value = row.find('.attribute-value').val().trim();
        let note = row.find('.attribute-note').val().trim();
        let sort = parseInt(row.find('.attribute-sort').val()) || 0;

        // Validate required fields
        if (!name) {
            alert('Please input attribute name!');
            attributes = null;
            return false;
        }

        // Check duplicate attribute
        let key = name;

        if (keys.includes(key)) {
            alert('Duplicate name found!');
            attributes = null;
            return false;
        }

        keys.push(key);

        // Add attribute to list
        attributes.push({
            id: id,
            attributeName: name,
            attributeValue: value,
            note: note,
            sort: sort
        });
    });

    return attributes;
}

function applyTableMode() {
    const isAdd = currentPageMode === PAGE_MODE.ADD;
    const isView = currentPageMode === PAGE_MODE.VIEW;
    const isEdit = currentPageMode === PAGE_MODE.EDIT;
    const tables = $("#variantTableBody, #attributeTableBody");

    // Disable all variant fields
    tables.find("input, select, textarea, button").prop("disabled", true);

    if (isAdd) {
        tables.find("input, select, textarea, button")
            .prop("disabled", false)
            .css("pointer-events", "auto");
    }

    if (isView) {
        tables.find(".btn-remove-variant, .btn-remove-attribute")
            .toggle(false);
    }

    if (isEdit) {
        tables.find(".edit-mode-field, .edit-mode-action")
            .prop("disabled", false)
            .css("pointer-events", "auto");

        tables.find(".edit-mode-action").show();
    }
}

function setFieldsDisabled(disabled) {
    $("#productPage")
        .find("input, select, textarea, button")
        .prop("disabled", disabled);

    $("#variantTableBody, #attributeTableBody")
        .find("input, select, textarea, button")
        .prop("disabled", disabled)
        .css("pointer-events", disabled ? "none" : "auto");
}