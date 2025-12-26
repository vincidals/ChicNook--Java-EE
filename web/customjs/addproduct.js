document.addEventListener('DOMContentLoaded', (event) => {
    const qtyInput = document.getElementById('quantity');
    const costInput = document.getElementById('price');
    const errorMsg = document.getElementById('message');

    qtyInput.addEventListener('input', () => {
        const value = parseFloat(qtyInput.value);
        if (isNaN(value) || value < 0) {
            qtyInput.value = 0;
        }
    });

    costInput.addEventListener('input', () => {
        const value = parseFloat(costInput.value);
        if (isNaN(value) || value < 0) {
            errorMsg.textContent = 'Price must be a non-negative number.';
        } else {
            errorMsg.textContent = '';
        }
    });
});

document.addEventListener('DOMContentLoaded', (event) => {
     loadFeatures();
});

async function loadFeatures() {
    const response = await fetch("LoadFeatures");

    if (response.ok) {
        const json = await response.json();
        const categoryList = json.categoryList;
        const colorList = json.colorList;

        loadSelect("categorySelect", categoryList, "name");
        loadSelect("colorSelect", colorList, "name");

        
    } else {
        document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center d-block";
        document.getElementById("message").innerHTML = "Please try again later";
    }
}


function loadSelect(selectTagId, list, property) {
    const selectTag = document.getElementById(selectTagId);
    const defaultOption = `<option value="0" disabled selected>Select a ${selectTagId === "categorySelect" ? "Category" : "Color"}</option>`;
    
    const options = list.map(item => {
        return `<option class="col-12" value="${item.id}">${item[property]}</option>`;
    }).join('');
    

    selectTag.innerHTML = defaultOption + options;
    selectTag.value = "0";
}


 


function changeProductImage() {
    var image = document.getElementById("imageuploader");

    image.onchange = function () {
        var file_count = image.files.length;

        if (file_count <= 3) {
            for (var x = 0; x < file_count; x++) {
                var file = this.files[x];
                var url = window.URL.createObjectURL(file);
                document.getElementById("img" + x).src = url;
            }
        } else {
            alert("You have uploaded " + file_count + " files. Please upload up to 3 files.");
        }
    };
}

async function ProductListing() {
    const categorySelectTag = document.getElementById("categorySelect");
    const titleTag = document.getElementById("title");
    const descriptionTag = document.getElementById("description");
    const colorSelectTag = document.getElementById("colorSelect");
    const priceTag = document.getElementById("price");
    const quantityTag = document.getElementById("quantity");
    const image = document.getElementById("imageuploader");

    const data = new FormData();
    data.append("categoryId", categorySelectTag.value);
    data.append("title", titleTag.value);
    data.append("description", descriptionTag.value);
    data.append("colorId", colorSelectTag.value);
    data.append("price", priceTag.value);
    data.append("quantity", quantityTag.value);

    // Append images to FormData
    const file_count = image.files.length;
    for (let x = 0; x < file_count; x++) {
        data.append("image" + x, image.files[x]);
    }

    // Print FormData contents
    for (let [key, value] of data.entries()) {
        console.log(`${key}: ${value}`);
    }


    try {
        const response = await fetch("ProductListing", {
            method: "POST",
            body: data
        });

        if (response.ok) {
            const json = await response.json();

            if (json.success) {
                // Reset the form fields
                categorySelectTag.value = "0";
                titleTag.value = "";
                descriptionTag.value = "";
                colorSelectTag.value = "0";
                priceTag.value = "";
                quantityTag.value = "1";

                // Reset image previews
                document.getElementById("img0").src = "img/addpic.svg";
                document.getElementById("img1").src = "img/addpic.svg";
                document.getElementById("img2").src = "img/addpic.svg";

                // Show success message
                document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center text-light align-items-center d-block genric-btn success circle";
                document.getElementById("message").innerHTML = json.content;

                // Hide message box after 5 seconds
                setTimeout(() => {
                    document.getElementById("msgBox").classList.value = "d-none";
                }, 5000);
            } else {
                // Show error message
                document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center d-block";
                document.getElementById("message").innerHTML = json.content;
            }
        } else {
            // Show general error message
            document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center d-block";
            document.getElementById("message").innerHTML = "Please try again later";
        }
    } catch (error) {
        console.error("Error during form submission:", error);
        document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center d-block";
        document.getElementById("message").innerHTML = "An unexpected error occurred. Please try again.";
    }
}

