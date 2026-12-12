
document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("menuSearch");

    const categoryButtons =
        document.querySelectorAll(".category-button");

    const categorySections =
        document.querySelectorAll(".category-section");

    const noResults =
        document.getElementById("noResults");

    let selectedCategory = "all";

    function filterMenu() {

        const searchText = searchInput
            ? searchInput.value.toLowerCase().trim()
            : "";

        let visibleItems = 0;

        categorySections.forEach(function (section) {

            const category = section.dataset.section;

            const categoryMatches =
                selectedCategory === "all" ||
                selectedCategory === category;

            const cards = section.querySelectorAll(".food-card");

            let visibleInCategory = 0;

            cards.forEach(function (card) {

                const nameElement = card.querySelector("h4");

                const descriptionElement =
                    card.querySelector(".food-description");

                const itemName = nameElement
                    ? nameElement.textContent.toLowerCase()
                    : "";

                const description = descriptionElement
                    ? descriptionElement.textContent.toLowerCase()
                    : "";

                const searchMatches =
                    itemName.includes(searchText) ||
                    description.includes(searchText);

                const show = categoryMatches && searchMatches;

                card.style.display = show ? "" : "none";

                if (show) {
                    visibleInCategory++;
                    visibleItems++;
                }

            });

            section.style.display =
                visibleInCategory > 0 ? "" : "none";

        });

        if (noResults) {
            noResults.hidden = visibleItems > 0;
        }

    }

    categoryButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            categoryButtons.forEach(function (btn) {
                btn.classList.remove("active");
            });

            button.classList.add("active");

            selectedCategory = button.dataset.category;

            filterMenu();

        });

    });

    if (searchInput) {
        searchInput.addEventListener("input", filterMenu);
    }

    document.querySelectorAll(".food-image").forEach(function (image) {

        image.addEventListener("error", function () {

            const placeholder = document.createElement("div");

            placeholder.className = "food-placeholder";
            placeholder.textContent = "Yomato";

            image.replaceWith(placeholder);

        });

    });

    filterMenu();

});
