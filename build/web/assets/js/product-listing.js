async function loadProductData() {
    try {
        const response = await fetch("LoadProductData");

        if (response.ok) {
            const json = await response.json();
            if (json.status) {

                const categorySelect = document.getElementById("productCategory");
                json.categoryList.forEach(item => {
                    const categoryOption = document.createElement("option");
                    categoryOption.value = item.id;
                    categoryOption.innerHTML = item.name;
                    categorySelect.appendChild(categoryOption);
                });

            } else {
                Swal.fire({
                    icon: 'error',
                    title: 'Oops...',
                    text: 'Something went wrong. Please try again later.'
                });
            }
        } else {
            Swal.fire({
                icon: 'warning',
                title: 'Failed to Load',
                text: 'Product loading failed. Please try again.'
            });
        }
    } catch (error) {
        console.error("Error:", error);
        Swal.fire({
            icon: 'error',
            title: 'Network Error',
            text: 'An unexpected error occurred. Please check your connection and try again.'
        });
    }
}

window.onload = loadProductData;

async function saveProduct() {
    const name = document.getElementById("productName").value.trim();
    const description = document.getElementById("productDescription").value.trim();
    const price = document.getElementById("price").value.trim();
    const qty = document.getElementById("quantity").value.trim();
    const categoryId = document.getElementById("productCategory").value;

    const img1 = document.getElementById("img1").files[0];
    const img2 = document.getElementById("img2").files[0];
    const img3 = document.getElementById("img3").files[0];

    const form = new FormData();
    form.append("name", name);
    form.append("description", description);
    form.append("price", price);
    form.append("qty", qty);
    form.append("categoryId", categoryId);

    form.append("img1", img1);
    form.append("img2", img2);
    form.append("img3", img3);

    try {
        const response = await fetch("SaveProduct", {
            method: "POST",
            body: form
        });

        const json = await response.json();
        if (json.status) {
            Swal.fire("Success", "Product saved successfully!", "success");
        } else {
            Swal.fire("Error", json.message, "error");
        }
    } catch (error) {
        console.error("Upload error:", error);
        Swal.fire("Error", "Network error occurred", "error");
    }
}

