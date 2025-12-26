//window.onload = function () {
//    loadProfile();
//    loadCities();
//    loadCheckoutItems();
//};

// Load profile information
function loadProfile() {
    fetch('LoadProfile', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
    })
        .then(async (response) => {
            console.log("Received raw response:", response);

            if (!response.ok) {
                throw new Error(`HTTP error! Status: ${response.status} ${response.statusText}`);
            }

            return await response.json(); // Await to handle JSON parsing errors gracefully
        })
        .then((data) => {
            console.log("Received JSON data:", JSON.stringify(data, null, 2));

            if (!data.success) {
                console.error("Error loading profile:", data.message);
                alert('Error loading profile: ' + data.message);
                return;
            }

            console.log("Updating fields with profile data...");
            updateProfileFields(data.userdata); // Update fields with received data
        })
        .catch((error) => {
            console.error("❗ Error occurred during profile load:", error.message);
            alert("Error loading profile. Please try again later.");
        });
}

// Helper function to populate or clear fields
function updateProfileFields(user) {
    const fields = {
        fname: user?.first_name || '',
        lname: user?.last_name || '',
        mobile: user?.mobile || '',
        email: user?.email || '',
        line1: user?.address?.line1 || '',
        line2: user?.address?.line2 || '',
        postal_code: user?.address?.postal_code || '',
        city: user?.address?.city_id || '',
    };

    for (const [id, value] of Object.entries(fields)) {
        const element = document.getElementById(id);
        if (element) {
            element.value = value;
        }
    }

    if (!user?.address || user.address === "No address found") {
        console.warn("⚠️ No address found, clearing address fields.");
    }
}



// Load cities
function loadCities() {
    fetch('LoadCities')
        .then(response => response.json())
        .then(data => {
            const citySelect = document.getElementById('city');
            citySelect.innerHTML = '<option value="0">Select a City</option>';
            data.cities.forEach(city => {
                const option = document.createElement('option');
                option.value = city.id;
                option.textContent = city.name;
                citySelect.appendChild(option);
            });
        })
        .catch(error => {
            alert("Error loading cities. Please try again.");
            console.error("Cities load error:", error);
        });
}

// Update profile image
function updateProfileImage() {
    const inputFile = document.getElementById('profileimg');
    const file = inputFile.files[0];
    const defaultImagePath = 'img/default_profile.jpg';
    const currentImage = document.getElementById('viewImg').src;

    if (file) {
        const formData = new FormData();
        formData.append('profileImage', file);
        fetch('UpdateProfileImageServlet', { method: 'POST', body: formData })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    document.getElementById('viewImg').src = data.imagePath;
                } else {
                    alert("Error uploading image.");
                }
            })
            .catch(error => {
                alert("Error uploading image.");
                console.error("Image upload error:", error);
            });
    } else if (currentImage.endsWith(defaultImagePath) || !currentImage) {
        document.getElementById('viewImg').src = defaultImagePath;
    }
}

// Update profile
function updateProfile() {
    const profileData = {
        firstName: document.getElementById('fname').value,
        lastName: document.getElementById('lname').value,
        mobile: document.getElementById('mobile').value,
        address1: document.getElementById('line1').value,
        address2: document.getElementById('line2').value,
        postalCode: document.getElementById('postal_code').value,
        cityId: document.getElementById('city').value
    };

    if (!profileData.address1 && !profileData.address2 && !profileData.postalCode && profileData.cityId === "0") {
        if (!confirm("You haven't entered a shipping address. Would you like to proceed?")) {
            return;
        }
    }

    fetch('UpdateProfile', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(profileData)
    })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                alert("Profile updated successfully");
                loadProfile();
            } else {
                alert("Error updating profile.");
            }
        })
        .catch(error => {
            alert("Error updating profile.");
            console.error("Profile update error:", error);
        });
}

function edittoggle() {
    // Get the input fields and select field by their IDs
    const line1 = document.getElementById('line1');
    const line2 = document.getElementById('line2');
    const postalCode = document.getElementById('postal_code');
    const city = document.getElementById('city'); // Assuming this is a select field

    // Enable the input fields and select field
    line1.disabled = false;
    line2.disabled = false;
    postalCode.disabled = false;
    city.disabled = false;
}

async function loadCheckoutItems() {
    try {
        const response = await fetch("LoadCartItems");

        if (response.ok) {
            const json = await response.json();
            console.log("checkout items"+json);

            if (json.length === 0) {
                // Handle empty cart
                console.log("Cart is empty");
                document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
                document.getElementById("message").innerHTML = "Your Cart Is Empty";
            } else {
                let cartItemContainer = document.getElementById("st-tbody");

                // Clear existing cart items
                cartItemContainer.innerHTML = "";
                cartItemContainer.classList.value="col-12";
                

                let totalQty = 0;
                let total = 0;
                let shippingCharge = 500.00; // Example shipping charge

                // Iterate over cart items
                json.forEach(item => {
                    let itemSubTotal = item.product.price * item.qty;

                    totalQty += item.qty;
                    total += itemSubTotal;

                    // Create a new row dynamically
                    let cartRow = document.createElement("tr");

                    // Create the cells
                    let titleCell = document.createElement("td");
                    titleCell.classList.value="col-6";
                    
                    let qtyCell = document.createElement("td");
                    qtyCell.classList.value="col-2";
                    
                    let subtotalCell = document.createElement("td");
                    subtotalCell.classList.value="col-4 text-end";

                    // Fill the cells with data
                    titleCell.textContent = item.product.title;
                    qtyCell.textContent = item.qty;
                    subtotalCell.textContent = "LKR "+new Intl.NumberFormat("en-US", {
                        minimumFractionDigits: 2
                    }).format(itemSubTotal)+"/=";

                    // Append the cells to the row
                    cartRow.appendChild(titleCell);
                    cartRow.appendChild(qtyCell);
                    cartRow.appendChild(subtotalCell);

                    // Append the row to the table body
                    cartItemContainer.appendChild(cartRow);
                });
                
                let tfoot = document.createElement("tfoot");
                tfoot.classList.value="mt-5 text-bold";
                // Update totals
                document.getElementById("st-subtotal").textContent = "LKR "+new Intl.NumberFormat("en-US", {
                    minimumFractionDigits: 2
                }).format(total)+"/=";
                
                document.getElementById("st-shipping-charge").textContent = "LKR "+new Intl.NumberFormat("en-US", {
                    minimumFractionDigits: 2
                }).format(shippingCharge)+"/=";

                document.getElementById("st-order-total-amount").textContent = "LKR "+new Intl.NumberFormat("en-US", {
                    minimumFractionDigits: 2
                }).format(total + shippingCharge)+"/=";
            }

        } else {
            // Handle non-200 HTTP responses
            document.getElementById("msgBox").classList.value = "col-12 d-flex justify-content-center align-items-center d-block position-absolute z-3";
            document.getElementById("message").innerHTML = "Failed to load cart items";

            setTimeout(() => {
                document.getElementById("msgBox").classList.value = "d-none";
            }, 3000);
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

async function checkout() {
    let first_name = document.getElementById("fname");
    let last_name = document.getElementById("lname");
    let city = document.getElementById("city");
    let address1 = document.getElementById("line1");
    let address2 = document.getElementById("line2");
    let postal_code = document.getElementById("postal_code");
    let mobile = document.getElementById("mobile");

    const data = {
        first_name: first_name.value,
        last_name: last_name.value,
        city_id: city.value,
        address1: address1.value,
        address2: address2.value,
        postal_code: postal_code.value,
        mobile: mobile.value
    };

    const response = await fetch("Checkout", {
        method: "POST",
        body: JSON.stringify(data),
        headers: {
            "Content-Type": "application/json"
        }
    });

    if (response.ok) {
        const json = await response.json();
        console.log(json.success);
        console.log(json.content);

        // Check if PayHere JSON is available
        if (json.success) {
            console.log(json.payHereJson);
            payhere.startPayment(json.payHereJson);
        } else {
            alert(json.content);
        }
    } else {
        console.log("Try again later");
    }
}

// PayHere JS SDK initialization (ensure the library is included)
payhere.onCompleted = function onCompleted(orderId) {
    console.log("Payment completed. Order ID: " + orderId);
    window.location.href = "confirmation.html?orderId=" + orderId;
};


payhere.onDismissed = function onDismissed() {
    console.log("Payment window dismissed.");
};

payhere.onError = function onError(error) {
    console.log("Error occurred: " + error);
};


