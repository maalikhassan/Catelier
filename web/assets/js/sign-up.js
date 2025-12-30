async function signUp() {
    const firstName = document.getElementById("firstName").value.trim();
    const lastName = document.getElementById("lastName").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();

    const user = {
        firstName: firstName,
        lastName: lastName,
        email: email,
        password: password
    };

    const userJson = JSON.stringify(user);

    try {
        const response = await fetch("SignUp", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: userJson
        });

        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                Swal.fire({
                    text: json.message,
                    icon: 'success',
                    timer: 2500,
                    showConfirmButton: false,
                    background: '#5D3A00',
                    color: '#F3E8D0',
                    iconColor: '#D2A679',
                     toast: true,
                    position: 'center'
                }).then(() => {
                    window.location = "verify-account.html";
                });
            } else {
                Swal.fire({
                    text: json.message,
                    icon: 'error',
                    timer: 2500,
                    showConfirmButton: false,
                    background: '#5D3A00',
                    color: '#F3E8D0',
                    iconColor: '#D2A679',
                     toast: true,
                    position: 'center'
                });
            }
        } else {
            Swal.fire({
                text: "Registration failed. Please try again.",
                icon: 'error',
                timer: 2500,
                showConfirmButton: false,
                background: '#5D3A00',
                color: '#F3E8D0',
                iconColor: '#D2A679',
                 toast: true,
                position: 'center'
            });
        }
    } catch (error) {
        Swal.fire({
            text: error.message,
            icon: 'error',
            timer: 2500,
            showConfirmButton: false,
            background: '#5D3A00',
            color: '#F3E8D0',
            iconColor: '#D2A679',
             toast: true,
            position: 'center'
        });
    }
}
