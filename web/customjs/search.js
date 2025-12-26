document.addEventListener("DOMContentLoaded", () => {
    let currentPage = 1; // Track the current page
    let debounceTimeout; // For debouncing the interval requests

    // Function to handle advanced search
    async function advancedsearch(firstResult = 0) {
        let category_id = document.querySelector('input[name="category"]:checked')?.value || null;
        let color_id = document.querySelector('input[name="color"]:checked')?.value || null;
        let price_start = document.getElementById("priceStart")?.value || null;
        let price_end = document.getElementById("priceEnd")?.value || null;
        let search_text = document.getElementById("searchText")?.value || null;

        const data = {
            category_id: category_id ? parseInt(category_id) : null,
            color_id: color_id ? parseInt(color_id) : null,
            price_start: price_start ? parseFloat(price_start) : null,
            price_end: price_end ? parseFloat(price_end) : null,
            search_text: search_text || null,
            first_result: firstResult
        };

        try {
            const response = await fetch("AdvancedSearch", {
                method: "POST",
                body: JSON.stringify(data),
                headers: {
                    "Content-Type": "application/json"
                }
            });

            if (response.ok) {
                const json = await response.json();
                console.log(json);

                if (json.success === true && json.content) {
                    updateProductView(json); // Update product view
                    updatePagination(json.totalCount || 0); // Update pagination based on total count
                } else {
                    displayNoResultsMessage(); // Display no results message
                }
            } else {
                console.error('Network error or bad response');
                alert('There was an issue with the server.');
            }
        } catch (error) {
            console.error('Fetch error:', error);
            alert('An error occurred while fetching data.');
        }
    }

    // Function to update the product view
    function updateProductView(json) {
        const container = document.getElementById("st-product-container");
        container.innerHTML = ""; // Clear previous content

        if (json.content && Array.isArray(json.content) && json.content.length > 0) {
            json.content.forEach(product => {
                const productElement = document.createElement("div");
                productElement.classList.add("col-lg-4", "col-sm-6");

                const productLink = document.createElement("a");
                productLink.classList.add("st-product-link");
                productLink.href = `single-product.html?id=${product.id}`;

                const productItem = document.createElement("div");
                productItem.classList.add("single_product_item");

                const productImage = document.createElement("img");
                productImage.classList.add("st-product-img");
                productImage.style.height = "200px";
                productImage.src = `product-images/${product.id}/image1.png`;
                productImage.alt = "Product Image";

                const productText = document.createElement("div");
                productText.classList.add("single_product_text");

                const productTitle = document.createElement("h4");
                productTitle.classList.add("st-product-title");
                productTitle.textContent = product.title;

                const productPrice = document.createElement("h3");
                productPrice.classList.add("st-product-price");
                productPrice.textContent = formatPrice(product.price);

                productText.appendChild(productTitle);
                productText.appendChild(productPrice);
                productItem.appendChild(productImage);
                productItem.appendChild(productText);
                productLink.appendChild(productItem);
                productElement.appendChild(productLink);

                container.appendChild(productElement);
            });
        } else {
            displayNoResultsMessage(); // Display no results message
        }
    }

    function formatPrice(price) {
        return `LKR${ price.toFixed(2)}`;
    }

    // Function to display no results message
    function displayNoResultsMessage() {
        const container = document.getElementById("st-product-container");
        container.innerHTML = ""; // Clear previous content

        const message = document.createElement("p");
        message.innerHTML = "Sorry, there are no products that match your search <br/> Maybe try something else?";
        message.style.textAlign = "center";
        message.style.padding = "50px";
        message.style.marginTop = "80px";
        message.style.color = "#ff3368";
        message.style.fontSize = "20px";

        container.appendChild(message);
    }

    // Update pagination
    function updatePagination(totalCount) {
        const paginationContainer = document.getElementById("pagination-container");
        paginationContainer.innerHTML = ""; // Clear existing pagination

        const totalPages = Math.ceil(totalCount / 12);

        for (let i = 1; i <= totalPages; i++) {
            const pageLink = document.createElement("a");
            pageLink.href = `#`;
            pageLink.textContent = i;
            pageLink.classList.add("page-link");

            pageLink.addEventListener("click", function(event) {
                event.preventDefault();
                currentPage = i;
                advancedsearch((i - 1) * 12); // Fetch the next set of products
            });

            paginationContainer.appendChild(pageLink);
        }
    }

    // Event listener for search button click
    const searchButton = document.getElementById("searchButton");
    if (searchButton) {
        searchButton.addEventListener("click", function() {
            advancedsearch(0); // Fetch products from the first page on search
        });
    }

    // Debounce function to limit how frequently advancedsearch is called
    function debounce(func, delay) {
        clearTimeout(debounceTimeout);
        debounceTimeout = setTimeout(func, delay);
    }

    // Set interval to update the search every 500ms
    setInterval(() => {
        debounce(() => advancedsearch(0), 500); // Fetch from the first page every 500ms
    }, 500);

    // Initial load
    advancedsearch(); // Fetch products when the page loads
});
