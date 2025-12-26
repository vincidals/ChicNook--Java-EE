

async function viewCart() {

    const response = await fetch("cart.html");

    if (response.ok) {

        const cartHtmlText = await response.text();
        
        const parser = new DOMParser();
        const cartHtml = parser.parseFromString(cartHtmlText,"text/html");
        const cart_main = cartHtml.getElementById("cart-main");
        
        document.getElementById("index-main").innerHTML = cart_main.innerHTML;
        loadCartItems();
    }
}