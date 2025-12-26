document.addEventListener("DOMContentLoaded", function () {
    const urlParams = new URLSearchParams(window.location.search);
    const orderId = urlParams.get('orderId'); // Assuming the order ID is passed in the query string

    if (orderId) {
        fetch('/LoadConfirmation', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: orderId // Send the order ID in the request body
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                // Populate order details
                document.getElementById('orderId').textContent = data.orderInfo.id;
                document.getElementById('orderDate').textContent = data.orderInfo.date_time;
                document.getElementById('subtotal').textContent = data.orderDetails.subtotal;
                document.getElementById('shippingCost').textContent = data.orderDetails.shippingCost;
                document.getElementById('total').textContent = data.orderDetails.total;

                // Populate addresses
                document.getElementById('billingAddress').textContent = `${data.billingAddress.line1}, ${data.billingAddress.city}, ${data.billingAddress.postal_code}`;
                document.getElementById('shippingAddress').textContent = `${data.shippingAddress.line1}, ${data.shippingAddress.city}, ${data.shippingAddress.postal_code}`;

                // Populate order items
                document.getElementById('orderItems').textContent = data.orderItems.itemsList;
            } else {
                alert(data.message || "Failed to load order details");
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert("An error occurred while loading the order details.");
        });
    } else {
        alert("Order ID is missing.");
    }
});


function populateOrderDetails(order) {
    const { orderInfo, billingAddress, shippingAddress, orderItems, orderDetails } = order;

    document.getElementById("order-info").innerHTML = `
        <li><p>Order Number</p><span>: ${orderInfo.id}</span></li>
        <li><p>Date</p><span>: ${new Date(orderInfo.date_time).toLocaleDateString()}</span></li>
        <li><p>Total</p><span>: USD ${orderDetails.total}</span></li>
        <li><p>Payment Method</p><span>: ${orderInfo.paymentMethod || 'N/A'}</span></li>
    `;

    document.getElementById("billing-address").innerHTML = `
        <li><p>Street</p><span>: ${billingAddress.line1}</span></li>
        <li><p>City</p><span>: ${billingAddress.city}</span></li>
        <li><p>Postcode</p><span>: ${billingAddress.postal_code}</span></li>
    `;

    document.getElementById("shipping-address").innerHTML = `
        <li><p>Street</p><span>: ${shippingAddress.line1}</span></li>
        <li><p>City</p><span>: ${shippingAddress.city}</span></li>
        <li><p>Postcode</p><span>: ${shippingAddress.postal_code}</span></li>
    `;

    document.getElementById("order-items").innerHTML = orderItems
        .map(
            (item) => `
            <tr>
                <th colspan="2"><span>${item.productName}</span></th>
                <th>x${item.qty}</th>
                <th><span>USD ${item.total}</span></th>
            </tr>
        `
        )
        .join("");

    document.getElementById("subtotal").innerText = `USD ${orderDetails.subtotal}`;
    document.getElementById("shipping").innerText = `USD ${orderDetails.shippingCost}`;
    document.getElementById("total").innerText = `USD ${orderDetails.total}`;
}
