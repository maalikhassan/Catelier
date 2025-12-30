async function adminLogin() {
    const email = document.getElementById("adminEmail").value.trim();
    const password = document.getElementById("adminPassword").value.trim();

    if (!email || !password) {
        Swal.fire({
            icon: 'warning',
            text: 'Please enter both email and password.',
            timer: 2500,
            showConfirmButton: false,
            background: '#5D3A00',
            color: '#F3E8D0',
            iconColor: '#D2A679',
            toast: true,
            position: 'center'
        });
        return;
    }

    const adminData = { email, password };

    try {
        const response = await fetch("AdminSignIn", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(adminData)
        });

        if (response.ok) {
            const json = await response.json();

            if (json.status) {
                Swal.fire({
                    icon: 'success',
                    text: 'Login Successful!',
                    timer: 1500,
                    showConfirmButton: false,
                    background: '#5D3A00',
                    color: '#F3E8D0',
                    iconColor: '#D2A679',
                    toast: true,
                    position: 'center'
                }).then(() => {
                    window.location = "admin.html";
                });
            } else {
                Swal.fire({
                    icon: 'error',
                    text: json.message,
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
                icon: 'error',
                text: 'Server error. Please try again later.',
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
            icon: 'error',
            text: error.message,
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
