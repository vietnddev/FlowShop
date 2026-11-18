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
                    <input type="number" class="form-control variant-price" value="0.00" min="0" step="0.01">
                </div>`
    ));

    // Opening Stock
    row.append($('<td>').append(
        `<input type="number" class="form-control form-control-sm variant-opening-stock" value="0" min="0">`
    ));

    // Reorder Level
    row.append($('<td>').append(
        `<input type="number" class="form-control form-control-sm variant-reorder-level" value="20" min="0">`
    ));

    // Status
    row.append($('<td class="text-center">').append(
        `<input type="checkbox" class="variant-status" checked>`
    ));

    // Remove
    row.append($('<td class="text-center variant-action-column">').append(
        `<button type="button" class="btn btn-sm btn-outline-danger btn-remove-variant" title="Remove variant">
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
    }

    $('#variantTableBody').append(row);

    return row;
}

function addAttributeRow(data = null) {
    let row = $('<tr>');

    // Name
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm attribute-name" placeholder="Name">`
    ));

    // Value
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm attribute-value" placeholder="Value">`
    ));

    // Note
    row.append($('<td>').append(
        `<input type="text" class="form-control form-control-sm attribute-note" placeholder="Note">`
    ));

    // Sort
    row.append($('<td>').append(
        `<input type="number" class="form-control form-control-sm attribute-sort" value="0" min="0">`
    ));

    // Remove
    row.append($('<td class="text-center attribute-action-column">').append(
        `<button type="button" class="btn btn-sm btn-outline-danger btn-remove-attribute" title="Remove attribute">
                    <i class="fas fa-trash" aria-hidden="true"></i>
                </button>`
    ));

    // Fill data
    if (data) {
        row.find('.attribute-name').val(data.attributeName || '');
        row.find('.attribute-value').val(data.attributeValue || '');
        row.find('.attribute-note').val(data.note || '');
        row.find('.attribute-sort').val(data.sort ?? 0);
    }

    $('#attributeTableBody').append(row);

    return row;
}

function collectVariantList() {
    let variants = [];
    let keys = [];

    $('#variantTableBody tr').each(function () {
        let row = $(this);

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
            color: {
                id: Number(colorId)
            },
            size: {
                id: Number(sizeId)
            },
            fabricType: {
                id: Number(fabricTypeId)
            },
            sku: sku,
            barcode: barcode,
            price: {
                retailPrice: retailPrice,
                wholesalePrice: retailPrice,
                costPrice: 0
            },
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

        // Add variant to list
        attributes.push({
            attributeName: name,
            attributeValue: value,
            note: note,
            sort: sort
        });
    });

    return attributes;
}