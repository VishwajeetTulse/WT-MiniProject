(function () {
    "use strict";

    var decimalInputs = document.querySelectorAll("[data-positive-decimal]");
    for (var i = 0; i < decimalInputs.length; i++) {
        decimalInputs[i].addEventListener("input", function () {
            var value = this.value.trim();
            if (!value) {
                this.setCustomValidity("");
                return;
            }

            var numberValue = Number(value);
            if (Number.isNaN(numberValue) || numberValue <= 0) {
                this.setCustomValidity("Enter a valid decimal amount greater than zero.");
            } else {
                this.setCustomValidity("");
            }
        });
    }

    var productForm = document.querySelector(".js-product-form");
    if (productForm) {
        productForm.addEventListener("submit", function (event) {
            var stockInput = productForm.querySelector("input[name='stock']");
            if (stockInput && Number(stockInput.value) < 0) {
                event.preventDefault();
                alert("Stock cannot be negative.");
            }
        });
    }

    var saleForm = document.querySelector(".js-sale-form");
    if (saleForm) {
        saleForm.addEventListener("submit", function (event) {
            var quantityInput = saleForm.querySelector("input[name='quantity']");
            if (quantityInput && Number(quantityInput.value) <= 0) {
                event.preventDefault();
                alert("Quantity must be greater than zero.");
            }
        });
    }
})();
