
document.addEventListener("DOMContentLoaded", function () {

    const clearCartForm = document.getElementById("clearCartForm");

    if (clearCartForm) {
        clearCartForm.addEventListener("submit", function (event) {

            const confirmed = confirm(
                "Are you sure you want to remove all items from your cart?"
            );

            if (!confirmed) {
                event.preventDefault();
            }
        });
    }

    const quantityInputs = document.querySelectorAll(
        '.quantity-form input[name="quantity"]'
    );

    quantityInputs.forEach(function (input) {

        input.addEventListener("change", function () {

            let quantity = parseInt(input.value, 10);

            if (isNaN(quantity) || quantity < 1) {
                input.value = 1;
            } else if (quantity > 20) {
                input.value = 20;
            }
        });
    });

});
