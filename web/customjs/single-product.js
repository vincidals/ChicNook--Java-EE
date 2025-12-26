window.onload = function () {
    loadsSingleProduct();
};

async function loadsSingleProduct() {
    console.log('Starting loadProduct function');

    const parameters = new URLSearchParams(window.location.search);
    console.log('URL Parameters:', parameters.toString());

    if (parameters.has("id")) {
        const productId = parameters.get("id");
        console.log('Product ID:', productId);

        try {
            const response = await fetch("LoadSingleProduct?id=" + productId);
            console.log('API Response Status:', response.status);

            if (response.ok) {
                const json = await response.json();
                console.log('API Response JSON:', json);

                const product = json.product;
                const pid = product.id;

                // Update product images
                const image1 = document.getElementById("image1");
                const image2 = document.getElementById("image2");
                const image3 = document.getElementById("image3");

                if (image1 && image2 && image3) {
                    image1.src = "product-images/" + pid + "/image1.png";
                    image2.src = "product-images/" + pid + "/image2.png";
                    image3.src = "product-images/" + pid + "/image3.png";
                } else {
                    console.error('Image elements not found');
                }

                // Update product details
                document.getElementById("product-title").innerHTML = product.title;
                document.getElementById("product-price").innerHTML = new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(product.price);
                document.getElementById("product-category").innerHTML = json.categoryName;
                document.getElementById("product-availability").innerHTML = product.qty === 0 ? "Out of Stock" : product.qty + " In Stock";
                document.getElementById("color-background").style.backgroundColor = product.color.name;
                document.getElementById("product-color").innerHTML = product.color.name;
                document.getElementById("product-description").innerHTML = product.description;

                // Load related products
                const similarProductContainer = document.getElementById("similar-product-main");
                similarProductContainer.innerHTML = ""; // Clear previous content

                if (json.relatedProducts && json.relatedProducts.length > 0) {
                    console.log("Processing Similar Products");

                    json.relatedProducts.forEach(item => {
                        const similarProductHTML = document.getElementById("similar-product").cloneNode(true);

                        similarProductHTML.querySelector(".similar-product-a1").href = "single-product.html?id=" + item.id;
                        similarProductHTML.querySelector(".similar-product-image").src = "product-images/" + item.id + "/image1.png";
                        similarProductHTML.querySelector(".similar-product-a2").href = "single-product.html?id=" + item.id;
                        similarProductHTML.querySelector(".similar-product-title").innerHTML = item.title;
                        similarProductHTML.querySelector(".similar-product-price").innerHTML = new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(item.price);
                        similarProductHTML.querySelector(".similar-product-color-border").style.borderColor = item.color.name;
                        similarProductHTML.querySelector(".similar-product-color").style.backgroundColor = item.color.name;

                        similarProductHTML.querySelector(".similar-product-add-to-cart-sub").addEventListener("click", (e) => {
                            addToCart(item.id, 1);
                            e.preventDefault();
                        });

                        similarProductContainer.appendChild(similarProductHTML);
                    });
                } else {
                    console.warn('No similar products found');
                }

                // Initialize slider
                $('.recent-product-activation').slick({
                    infinite: true,
                    slidesToShow: 4,
                    slidesToScroll: 4,
                    arrows: true,
                    prevArrow: '<button class="slide-arrow prev-arrow"><i class="fal fa-long-arrow-left"></i></button>',
                    nextArrow: '<button class="slide-arrow next-arrow"><i class="fal fa-long-arrow-right"></i></button>',
                    responsive: [
                        { breakpoint: 1199, settings: { slidesToShow: 3, slidesToScroll: 3 } },
                        { breakpoint: 991, settings: { slidesToShow: 2, slidesToScroll: 2 } },
                        { breakpoint: 479, settings: { slidesToShow: 1, slidesToScroll: 1 } }
                    ]
                });

            } else {
                console.error('Response not OK, redirecting to index.html');
                window.location.href = "index.html";
            }

        } catch (error) {
            console.error('Error fetching product data:', error);
        }

    } else {
        console.warn('No product ID found in URL, redirecting to index.html');
        window.location.href = "index.html";
    }
}
