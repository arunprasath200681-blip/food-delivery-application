
document.addEventListener("DOMContentLoaded", function () {

    const addressForm = document.getElementById("addressForm");

    if (!addressForm) {
        return;
    }

    const pincodeInput = document.getElementById("pincode");

    pincodeInput.addEventListener("input", function () {

        // Allow only six numeric digits.
        this.value = this.value.replace(/[^0-9]/g, "").slice(0, 6);

    });

    addressForm.addEventListener("submit", function (event) {

        const addressType =
            document.getElementById("addressType").value;

        const fullAddress =
            document.getElementById("fullAddress").value.trim();

        const city =
            document.getElementById("city").value.trim();

        const state =
            document.getElementById("state").value.trim();

        const pincode = pincodeInput.value.trim();

        if (!addressType || !fullAddress || !city || !state) {
            event.preventDefault();
            alert("Please fill in all address details.");
            return;
        }

        if (!/^[0-9]{6}$/.test(pincode)) {
            event.preventDefault();
            alert("Please enter a valid 6-digit pincode.");
            pincodeInput.focus();
            return;
        }

    });

});
