
document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("restaurantSearch");
    const searchButton = document.getElementById("searchButton");
    const restaurantCards = document.querySelectorAll(".restaurant-card");
    const noResults = document.getElementById("noResults");

    function searchRestaurants() {

        const searchValue = searchInput.value.trim().toLowerCase();
        let visibleCount = 0;

        restaurantCards.forEach(function (card) {

            const restaurantName =
                card.getAttribute("data-name").toLowerCase();

            if (restaurantName.includes(searchValue)) {
                card.style.display = "";
                visibleCount++;
            } else {
                card.style.display = "none";
            }
        });

        if (noResults) {
            noResults.hidden = visibleCount !== 0;
        }
    }

    if (searchInput && searchButton) {

        searchButton.addEventListener("click", searchRestaurants);

        searchInput.addEventListener("input", searchRestaurants);

        searchInput.addEventListener("keydown", function (event) {
            if (event.key === "Enter") {
                searchRestaurants();
            }
        });
    }

});
