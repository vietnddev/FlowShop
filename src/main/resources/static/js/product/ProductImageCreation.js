// =====================================================
// PRODUCT IMAGE MANAGEMENT
// =====================================================

let productImages = [];   // New local File objects
let existingImages = [];  // Existing server images: { id, url }

let selectedImageIndex = -1;


// -----------------------------------------------------
// IMAGE URL CACHE
// -----------------------------------------------------

const imageUrlMap = new WeakMap();

function getImageUrl(file) {

    if (!imageUrlMap.has(file)) {
        imageUrlMap.set(
            file,
            URL.createObjectURL(file)
        );
    }

    return imageUrlMap.get(file);
}

function revokeImageUrl(file) {

    if (file && imageUrlMap.has(file)) {

        URL.revokeObjectURL(
            imageUrlMap.get(file)
        );

        imageUrlMap.delete(file);
    }
}


// =====================================================
// DOCUMENT READY
// =====================================================

$(document).ready(function () {

    // -------------------------------------------------
    // ADD IMAGE
    // -------------------------------------------------

    $('#btnAddProductImage').on('click', function () {

        $('#productImageInput')
            .removeData('change-index')
            .click();
    });


    // -------------------------------------------------
    // CHANGE IMAGE
    // -------------------------------------------------

    $('#btnChangeProductImage').on('click', function () {

        if (selectedImageIndex >= 0) {

            $('#productImageInput')
                .data(
                    'change-index',
                    selectedImageIndex
                )
                .click();
        }
    });


    // -------------------------------------------------
    // FILE INPUT CHANGE
    // -------------------------------------------------

    $('#productImageInput').on('change', function (e) {

        const files = Array.from(e.target.files)
            .filter(function (file) {
                return file.type.startsWith('image/');
            });

        if (files.length === 0) {
            return;
        }

        const changeIndex =
            $(this).data('change-index');


        // =============================================
        // CHANGE IMAGE
        // =============================================

        if (changeIndex !== undefined) {

            /*
             * Existing server image
             */
            if (
                changeIndex <
                existingImages.length
            ) {

                const image =
                    existingImages[changeIndex];

                if (
                    mvPageMode === PAGE_MODE.EDIT
                ) {

                    changeExistingImage(
                        image.id,
                        files[0],
                        changeIndex
                    );
                }
            }

            /*
             * New local image
             */
            else {

                const newImageIndex =
                    changeIndex -
                    existingImages.length;

                const oldFile =
                    productImages[newImageIndex];

                revokeImageUrl(oldFile);

                productImages[newImageIndex] =
                    files[0];

                selectedImageIndex =
                    changeIndex;

                renderImages();
            }
        }


            // =============================================
            // ADD NEW IMAGE(S)
        // =============================================

        else {

            productImages.push(...files);

            if (selectedImageIndex === -1) {

                selectedImageIndex =
                    existingImages.length;
            }

            renderImages();


            /*
             * EDIT mode:
             * upload immediately
             */
            if (
                mvPageMode === PAGE_MODE.EDIT
            ) {

                files.forEach(function (file) {

                    uploadNewImage(file);

                });
            }
        }


        // Reset file input
        $(this)
            .removeData('change-index')
            .val('');
    });


    // -------------------------------------------------
    // SELECT THUMBNAIL
    // -------------------------------------------------

    $('#productImageGallery').on(
        'click',
        '.image-thumbnail-box',
        function (e) {

            // Ignore remove button click
            if (
                $(e.target)
                    .closest('.btn-remove-image')
                    .length
            ) {
                return;
            }

            selectedImageIndex =
                Number(
                    $(this).data('index')
                );

            showPreview();
        }
    );


    // -------------------------------------------------
    // REMOVE IMAGE
    // -------------------------------------------------

    $('#productImageGallery').on(
        'click',
        '.btn-remove-image',
        function (e) {

            e.preventDefault();
            e.stopPropagation();

            const $box =
                $(this).closest(
                    '.image-thumbnail-box'
                );

            const type =
                $box.data('type');

            const index =
                Number(
                    $box.data('index')
                );


            // =========================================
            // EXISTING SERVER IMAGE
            // =========================================

            if (type === 'existing') {

                const image =
                    existingImages[index];

                if (!confirm(
                    'Are you sure you want to delete this image?'
                )) {
                    return;
                }

                /*
                 * In EDIT mode:
                 * delete from server
                 */
                if (
                    mvPageMode === PAGE_MODE.EDIT
                ) {

                    deleteExistingImage(
                        image.id,
                        index
                    );
                }

                return;
            }


            // =========================================
            // NEW LOCAL IMAGE
            // =========================================

            const newImageIndex =
                index -
                existingImages.length;

            const removedFile =
                productImages[newImageIndex];

            revokeImageUrl(
                removedFile
            );

            productImages.splice(
                newImageIndex,
                1
            );

            updateSelectedImageAfterRemove();

            renderImages();
        }
    );


    // Initial render
    renderImages();
});


// =====================================================
// RENDER ALL IMAGES
// =====================================================

function renderImages() {
    const gallery =
        $('#productImageGallery');


    // Remove old thumbnails
    gallery
        .find('.image-thumbnail-box')
        .remove();


    // =================================================
    // EXISTING SERVER IMAGES
    // =================================================

    $.each(
        existingImages,
        function (index, image) {

            const box = $(`
                <div class="image-thumbnail-box existing-image"
                     data-type="existing"
                     data-index="${index}">

                    <img src="${image.url}"
                         alt="Product image">

                    <button type="button"
                            class="btn btn-danger btn-sm btn-remove-image"
                            title="Remove image">

                        <i class="fas fa-times"
                           aria-hidden="true"></i>

                    </button>

                </div>
            `);


            if (
                index === selectedImageIndex
            ) {

                box.addClass('active');
            }


            $('#btnAddProductImage')
                .before(box);
        }
    );


    // =================================================
    // NEW LOCAL IMAGES
    // =================================================

    $.each(
        productImages,
        function (index, file) {

            const imageIndex =
                existingImages.length +
                index;

            const box = $(`
                <div class="image-thumbnail-box new-image"
                     data-type="new"
                     data-index="${imageIndex}">

                    <img src="${getImageUrl(file)}"
                         alt="Product image">

                    <button type="button"
                            class="btn btn-danger btn-sm btn-remove-image"
                            title="Remove image">

                        <i class="fas fa-times"
                           aria-hidden="true"></i>

                    </button>

                </div>
            `);


            if (
                imageIndex === selectedImageIndex
            ) {

                box.addClass('active');
            }


            $('#btnAddProductImage')
                .before(box);
        }
    );


    showPreview();


    setProductImageEditable(
        mvPageMode !== PAGE_MODE.VIEW
    );
}


// =====================================================
// SHOW SELECTED IMAGE
// =====================================================

function showPreview() {

    const totalImages =
        existingImages.length +
        productImages.length;

    // No image
    if (
        selectedImageIndex < 0 ||
        selectedImageIndex >= totalImages
    ) {

        $('#productImagePreview')
            .attr('src', '')
            .addClass('d-none');

        $('#imagePreviewEmpty')
            .removeClass('d-none');

        $('#btnChangeProductImage')
            .addClass('d-none');

        return;
    }


    let imageUrl;


    // Existing image
    if (
        selectedImageIndex <
        existingImages.length
    ) {

        imageUrl =
            existingImages[selectedImageIndex].url;

    } else {

        // New image
        const newImageIndex =
            selectedImageIndex -
            existingImages.length;

        imageUrl =
            getImageUrl(
                productImages[newImageIndex]
            );
    }


    // Show preview
    $('#imagePreviewEmpty')
        .addClass('d-none');

    $('#productImagePreview')
        .attr('src', imageUrl)
        .removeClass('d-none');


    // Active thumbnail
    $('.image-thumbnail-box')
        .removeClass('active');

    $('.image-thumbnail-box[data-index="' +
        selectedImageIndex +
        '"]')
        .addClass('active');


    // Let setProductImageEditable()
    // control the Change button
}


// =====================================================
// ENABLE / DISABLE IMAGE EDITING
// =====================================================

function setProductImageEditable(isEditable) {
    $('#btnAddProductImage').toggle(isEditable);

    $('#btnChangeProductImage')
        .toggleClass(
            'd-none',
            !(isEditable && selectedImageIndex >= 0)
        );

    $('.btn-remove-image')
        .toggle(isEditable);
}


// =====================================================
// UPDATE SELECTED INDEX AFTER DELETE
// =====================================================

function updateSelectedImageAfterRemove() {

    const totalImages =
        existingImages.length +
        productImages.length;


    if (totalImages === 0) {

        selectedImageIndex = -1;

    } else {

        selectedImageIndex =
            Math.min(
                selectedImageIndex,
                totalImages - 1
            );
    }
}


// =====================================================
// LOAD EXISTING IMAGES FROM PRODUCT API
// =====================================================

function renderProductImages(
    images
) {

    /*
     * Backend response:
     *
     * [
     *     {
     *         id: 1,
     *         url: "..."
     *     },
     *     {
     *         id: 2,
     *         url: "..."
     *     }
     * ]
     */

    existingImages =
        images || [];

    productImages = [];

    selectedImageIndex =
        existingImages.length > 0
            ? 0
            : -1;

    renderImages();
}


// =====================================================
// UPLOAD NEW IMAGE
// =====================================================

function uploadNewImage(
    file
) {

    const $btnAdd =
        $('#btnAddProductImage');


    setButtonLoading(
        $btnAdd,
        true
    );


    const formData =
        new FormData();

    formData.append(
        'image',
        file
    );


    $.ajax({

        url:
            mvHostURLCallApi +
            '/product/' +
            mvProductId +
            '/images',

        type: 'POST',

        data: formData,

        processData: false,
        contentType: false,


        success: function (response) {

            if (
                response.status !== 'OK'
            ) {

                showErrorModal(
                    response.message ||
                    'Could not upload image'
                );

                return;
            }


            /*
             * Backend returns:
             *
             * {
             *     id: 123,
             *     url: "..."
             * }
             */

            const savedImage =
                response.data;


            // -----------------------------------------
            // Remove local File
            // -----------------------------------------

            const fileIndex =
                productImages.indexOf(
                    file
                );

            if (
                fileIndex !== -1
            ) {

                revokeImageUrl(
                    file
                );

                productImages.splice(
                    fileIndex,
                    1
                );
            }


            // -----------------------------------------
            // Add saved server image
            // -----------------------------------------

            existingImages.push(
                savedImage
            );


            selectedImageIndex =
                existingImages.length - 1;


            renderImages();
        },


        error: function (xhr) {

            let message =
                'Could not upload image';

            try {

                message =
                    JSON.parse(
                        xhr.responseText
                    ).message ||
                    message;

            } catch (e) {
            }


            showErrorModal(
                message
            );
        },


        complete: function () {

            setButtonLoading(
                $btnAdd,
                false
            );
        }
    });
}


// =====================================================
// CHANGE EXISTING IMAGE
// =====================================================

function changeExistingImage(
    imageId,
    file,
    index
) {

    const $btnChange =
        $('#btnChangeProductImage');


    setButtonLoading(
        $btnChange,
        true
    );


    const formData =
        new FormData();

    formData.append(
        'image',
        file
    );


    $.ajax({
        url: mvHostURLCallApi + '/product/' + mvProductId + '/images/' + imageId,
        type: 'PUT',
        data: formData,
        processData: false,
        contentType: false,

        success: function (response) {
            if (response.status !== 'OK') {
                showErrorModal(response.message || 'Could not change image');
                return;
            }

            /*
             * Backend returns:
             *
             * {
             *     id: 101,
             *     url: "new-image.jpg"
             * }
             */

            existingImages[index] = response.data;
            selectedImageIndex = index;

            renderImages();
        },


        error: function (xhr) {

            let message =
                'Could not change image';

            try {

                message =
                    JSON.parse(
                        xhr.responseText
                    ).message ||
                    message;

            } catch (e) {
            }


            showErrorModal(
                message
            );
        },


        complete: function () {

            setButtonLoading(
                $btnChange,
                false
            );
        }
    });
}


// =====================================================
// DELETE EXISTING IMAGE
// =====================================================

function deleteExistingImage(imageId, index) {

    const $button = $('#productImageGallery')
        .find('.image-thumbnail-box[data-type="existing"]').eq(index).find('.btn-remove-image');

    setButtonLoading($button, true);

    $.ajax({url: mvHostURLCallApi + '/product/' + mvProductId + '/images/' + imageId, type: 'DELETE',
        success: function (response) {
            if (response.status !== 'OK') {
                showErrorModal(response.message || 'Could not delete image');
                return;
            }

            /*
             * Only remove from JS state
             * after DELETE succeeds.
             */
            existingImages.splice(index, 1);

            updateSelectedImageAfterRemove();

            renderImages();
        },


        error: function (xhr) {
            let message = 'Could not delete image';
            try {
                message = JSON.parse(xhr.responseText).message || message;
            } catch (e) {
            }


            showErrorModal(message);
        },

        complete: function () {
            setButtonLoading($button, false);
        }
    });
}


// =====================================================
// GET NEW PRODUCT IMAGES
// =====================================================

function getProductImages() {

    return productImages;
}