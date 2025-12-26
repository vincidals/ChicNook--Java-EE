async function addToCart(productId, quantity) {
    try {
        const response = await fetch(`AddToCart?id=${productId}&qty=${quantity}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        const result = await response.json();

        if (response.ok) {
            if (result.success) {
                // Product added successfully, show a success message
                alert(result.content);
            } else {
                // Handle errors like unavailable quantity or invalid inputs
                alert(result.content);
            }
        } else {
            console.error('Server Error: Failed to add product to cart');
        }
    } catch (error) {
        console.error('Error:', error);
    }
}

document.getElementById("add-to-cart-main").addEventListener("click", (e) => {
    const urlParams = new URLSearchParams(window.location.search);
    const productId = urlParams.get('id');
    const quantity = document.getElementById("add-to-cart-qty").value;

    if (quantity && productId) {
        addToCart(productId, quantity);
    } else {
        alert('Invalid quantity or product ID');
    }

    e.preventDefault();
});
