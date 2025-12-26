async function verifyAcount() {

    const dto = {
        verification: document.getElementById("verification").value
    };


    const response = await fetch(
            "Verification",
            {
                method: "POST",
                body: JSON.stringify(dto),
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) {
        const json = await response.json();

        if (json.success) {
            document.getElementById("msgBox").classList.value = "d-none";
            window.location = "index.html";
        } else {

            document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center shadow d-block";
            document.getElementById("message").innerHTML = json.content;
        }

    } else {
        document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center shadow d-block";
        document.getElementById("message").innerHTML = "Please try again later";
    }
}