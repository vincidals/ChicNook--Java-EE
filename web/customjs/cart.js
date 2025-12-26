window.onload = loadCartItems;

async function loadCartItems() {
    try {
        const response = await fetch("LoadCartItems");

        if (response.ok) {
            const json = await response.json();

            if (json.length === 0) {
                // Handle empty cart
                console.log("Cart is empty");

                document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
                document.getElementById("message").innerHTML = "Your Cart Is Empty";
                    
                
            } else {
                let cartItemContainer = document.getElementById("cart-item-container");

                // Clear existing cart items
                cartItemContainer.innerHTML = "";

                let totalQty = 0;
                let total = 0;

                // Iterate over cart items
                json.forEach(item => {
                    let itemSubTotal = item.product.price * item.qty;

                    totalQty += item.qty;
                    total += itemSubTotal;

                    // Create a new row dynamically with remove button
                    let cartRow = `
                        <tr>
                            <td>
                                <div class="media">
                                    <div class="d-flex">
                                        <a id="cart-item-a" href="single-product.html?id=${item.product.id}">
                                            <img style="height:80px" id="cart-item-img" src="product-images/${item.product.id}/image1.png" alt="${item.product.title}" />
                                        </a>
                                    </div>
                                    <div class="media-body">
                                        <p id="cart-item-title">${item.product.title}</p>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <h5 id="cart-item-price">${new Intl.NumberFormat("en-US", {
                                    minimumFractionDigits: 2
                                }).format(item.product.price)}</h5>
                            </td>
                            <td>
                                <div class="product_count">
                                    <span class="input-number-decrement"><i class="ti-angle-down"></i></span>
                                    <input id="cart-item-qty" class="input-number" type="text" value="${item.qty}" min="0" max="10">
                                    <span class="input-number-increment"><i class="ti-angle-up"></i></span>
                                </div>
                            </td>
                            <td>
                                <h5 id="cart-item-subtotal">${new Intl.NumberFormat("en-US", {
                                    minimumFractionDigits: 2
                                }).format(itemSubTotal)}</h5>
                            </td>
                            <td>
                                <button class="genric-btn danger circle" onclick="removeCartItem(${item.product.id})">Remove</button>
                            </td>
                        </tr>
                    `;

                    // Append the new row to the table body
                    cartItemContainer.insertAdjacentHTML("beforeend", cartRow);
                });

                // Update totals
                document.getElementById("cart-total").innerHTML = new Intl.NumberFormat("en-US", {
                    minimumFractionDigits: 2
                }).format(total);
            }

        } else {
            // Handle non-200 HTTP responses
            document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
            document.getElementById("message").innerHTML = "Failed to load cart items";

           
                document.getElementById("msgBox").classList.value = "d-none";
            
        }
    } catch (error) {
        // Handle fetch or JSON parsing errors
        console.error("Error loading cart items:", error);

        document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
        document.getElementById("message").innerHTML = "An error occurred while loading the cart.";

        setTimeout(() => {
            document.getElementById("msgBox").classList.value = "d-none";
        }, 3000);
    }
}

// Function to remove a cart item
async function removeCartItem(productId) {
    // Prompt for confirmation before removing the item
    const confirmed = confirm("Are you sure you want to remove this item from your cart?");
    if (!confirmed) {
        return; // Exit the function if the user cancels
    }

    try {
        const response = await fetch("RemoveCartItem", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: `productId=${productId}`
        });

        if (response.ok) {
            const jsonResponse = await response.json();
            console.log(jsonResponse.message); // Log message from server

            if (jsonResponse.message === "Item removed successfully.") {
                document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
                document.getElementById("message").innerHTML = "Item removed successfully.";

                setTimeout(() => {
                    document.getElementById("msgBox").classList.value = "d-none";
                    loadCartItems(); // Reload the cart after removal
                }, 1000);
            } else {
                document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
                document.getElementById("message").innerHTML = "Failed to remove item.";

                    setTimeout(() => {
                    document.getElementById("msgBox").classList.value = "d-none";
                    location.reload(); // Reload the page after successful removal
                }, 1000);
            }
        } else {
            document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
            document.getElementById("message").innerHTML = "Error removing item from cart.";

            setTimeout(() => {
                document.getElementById("msgBox").classList.value = "d-none";
            }, 3000);
        }
    } catch (error) {
        console.error("Error removing item:", error);

        document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
        document.getElementById("message").innerHTML = "An error occurred while removing the item.";

        setTimeout(() => {
            document.getElementById("msgBox").classList.value = "d-none";
        }, 3000);
    }
    loadCartItems();
}

