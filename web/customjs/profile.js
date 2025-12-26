window.onload = function () {
    loadProfile();
    loadCities();
};

// Load profile information
function loadProfile() {
    console.log("🔄 Starting to load profile...");

    fetch('LoadProfile', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
    })
        .then(async (response) => {
            console.log("✅ Received raw response:", response);

            if (!response.ok) {
                throw new Error(`HTTP error! Status: ${response.status} ${response.statusText}`);
            }

            return await response.json(); // Await to handle JSON parsing errors gracefully
        })
        .then((data) => {
            console.log("📩 Received JSON data:", JSON.stringify(data, null, 2));

            if (!data.success) {
                console.error("❌ Error loading profile:", data.message);
                alert('Error loading profile: ' + data.message);
                return;
            }

            console.log("👤 Updating fields with profile data...");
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

// Sign out
function SignOut() {
    if (confirm("Are you sure you want to sign out?")) {
        fetch("SignOut", { method: 'GET' })
            .then(() => window.location.href = 'login.html')
            .catch(error => console.error("Sign out error:", error));
    }
}
