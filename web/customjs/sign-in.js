async function signIn() {

    const user_dto = {
        email: document.getElementById("email").value,
        password: document.getElementById("password").value
    };

    const response = await fetch(
            "SignIn",
            {
                method: "POST",
                body: JSON.stringify(user_dto),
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

            if (json.content === "Unverified") {
                document.getElementById("msgBox").classList.value = "d-none";
                window.location = "verify.html";
            } else {
                document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center shadow d-block";
                document.getElementById("message").innerHTML = json.content;
            }
        }

    } else {
        document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center shadow d-block";
        document.getElementById("message").innerHTML = "Please try again later";
    }
}