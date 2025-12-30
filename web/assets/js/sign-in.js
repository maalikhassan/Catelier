async function signIn() {
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();

    const signIn = {
        email: email,
        password: password
    };

    const signInJson = JSON.stringify(signIn);

    try {
        const response = await fetch("SignIn", {
            method: "POST",
            body: signInJson,
            headers: {
                "Content-Type": "application/json"
            }
        });

        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                if (json.message === "1") {
                    Swal.fire({
                        text: 'Please verify your account via email.',
                        icon: 'info',
                        timer: 2500,
                        showConfirmButton: false,
                        background: '#5D3A00',
                        color: '#F3E8D0',
                        iconColor: '#D2A679',
                        toast: true,
                        position: 'center'
                    });
                    setTimeout(() => {
                        window.location = "verify-account.html";
                    }, 2500);
                } else {
                    Swal.fire({
                        text: 'Login successful. Redirecting...',
                        icon: 'success',
                        timer: 2500,
                        showConfirmButton: false,
                        background: '#5D3A00',
                        color: '#F3E8D0',
                        iconColor: '#D2A679',
                        toast: true,
                        position: 'center'
                    });
                    setTimeout(() => {
                        window.location = "index.html";
                    }, 2500);
                }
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
                text: 'Sign in failed. Please try again later.',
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
