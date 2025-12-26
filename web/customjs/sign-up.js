async function signUp() {

    const user_dto = {
        first_name: document.getElementById("first_name").value,
        last_name: document.getElementById("last_name").value,
        email: document.getElementById("email").value,
        password: document.getElementById("password").value,
        mobile: document.getElementById("mobile").value
    };

    const response = await fetch(
            "SignUp",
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
            window.location = "verify.html";
        } else {
            document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center shadow d-block";
            document.getElementById("message").innerHTML = json.content;
        }

    } else {
        document.getElementById("msgBox").classList.value = "d-flex mb--30 justify-content-center align-items-center shadow d-block";
        document.getElementById("message").innerHTML = "Please try again later";
    }
}