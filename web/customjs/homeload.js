window.onload=loadProducts();
async function loadProducts() {
    try {
        // Show loading message or spinner here (optional)
        const response = await fetch("LoadProducts");

        if (response.ok) {
            const json = await response.json();
            const productList = json.products;

            // Log the entire product list
            console.log("Full Product List:", productList);

            if (productList && productList.length > 0) {
                let i = 1;
                // Only get the last 4 products
                const Products = productList.slice(-8);

                Products.forEach(product => {
                    document.getElementById("st-product-title-" + i).innerHTML = product.title;
                    document.getElementById("st-product-link-" + i).href = "single-product.html?id=" + product.id;
                    document.getElementById("st-product-img-" + i).src = "product-images/" + product.id + "/image1.png";
                    document.getElementById("st-product-price-" + i).innerHTML = new Intl.NumberFormat(
                        "en-US",
                        { minimumFractionDigits: 2 }
                    ).format(product.price);

                    i++;
                });
            } else {
                console.log("No products available");
            }
        } else {
            console.error("Failed to fetch products:", response.status);
        }
    } catch (error) {
        console.error("Error loading products:", error);
    } finally {
        // Hide loading message or spinner here (optional)
    }
}
