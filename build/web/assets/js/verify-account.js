async function verifyAccount() {
    const verificationCode = document.getElementById("verificationCode").value.trim();

    const verification = { verificationCode };
    const verificationJson = JSON.stringify(verification);

    try {
        const response = await fetch("VerifyAccount", {
            method: "POST",
            body: verificationJson,
            headers: {
                "Content-Type": "application/json"
            }
        });

        if (response.ok) {
            const json = await response.json();

            if (json.status) {
                Swal.fire({
                    text: 'Verification successful. Redirecting...',
                    icon: 'success',
                    timer: 2500,
                    showConfirmButton: false,
                    background: '#5D3A00',
                    color: '#F3E8D0',
                    iconColor: '#D2A679',
                     toast: true,
                    position: 'center'
                }).then(() => {
                    window.location = "index.html";
                });
            } else {
                if (json.message === "Email not found.") {
                    Swal.fire({
                        text: 'Email not found. Redirecting to sign in.',
                        icon: 'error',
                        timer: 2500,
                        showConfirmButton: false,
                        background: '#5D3A00',
                        color: '#F3E8D0',
                        iconColor: '#D2A679',
                         toast: true,
                        position: 'center'
                    }).then(() => {
                        window.location = "sign-in.html";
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
            }
        } else {
            Swal.fire({
                text: 'Verification failed. Please try again.',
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
