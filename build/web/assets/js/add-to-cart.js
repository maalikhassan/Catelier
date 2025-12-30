async function addToCart() {
    const qty = parseInt(document.getElementById("qty").value);
    const productId = new URLSearchParams(window.location.search).get("id");
    console.log(qty);
    console.log(productId);

    if (!qty || qty <= 0) {
        Swal.fire({
            icon: 'warning',
            title: 'Invalid Quantity',
             toast: true,
            text: 'Please enter a valid quantity.'
        });
        return;
    }

    try {
        const response = await fetch(`AddToCart?prId=${productId}&qty=${qty}`);
        const json = await response.json();

        if (response.ok && json.status) {
            Swal.fire({
                icon: 'success',
                title: 'Added to Cart!',
                text: json.message || 'Product successfully added to your cart.',
                timer: 2000,
                toast: true,
                showConfirmButton: false
            });
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Failed!',
                 toast: true,
                text: json.message || 'Failed to add product to cart.',
            });
        }
    } catch (error) {
        Swal.fire({
            icon: 'error',
            title: 'Error!',
             toast: true,
            text: 'Something went wrong. Please try again.',
        });
        console.error(error);
    }
}