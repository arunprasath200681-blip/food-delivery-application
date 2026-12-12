
document.addEventListener("DOMContentLoaded", function () {

    const restaurantImage =
        document.querySelector(".restaurant-image");

    if (restaurantImage) {

        restaurantImage.addEventListener("error", function () {

            const placeholder = document.createElement("div");

            placeholder.className = "image-placeholder";
            placeholder.textContent = "Yomato";

            restaurantImage.replaceWith(placeholder);
        });
    }

});
