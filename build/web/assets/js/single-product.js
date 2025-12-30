document.addEventListener("DOMContentLoaded", loadData);

async function loadData() {
    const searchParams = new URLSearchParams(window.location.search);
    if (searchParams.has("id")) {
        const productId = searchParams.get("id");

        try {
            const response = await fetch("LoadSingleProduct?id=" + productId);
            if (!response.ok) throw new Error("Network error");

            const json = await response.json();
            if (!json.status) {
                window.location = "index.html";
                return;
            }

            const p = json.product;

            document.getElementById("image1").src = `product-images/${p.id}/image1.jpg`;
            document.getElementById("thumb-image1").src = `product-images/${p.id}/image1.jpg`;
            document.getElementById("thumb-image2").src = `product-images/${p.id}/image2.jpg`;
            document.getElementById("thumb-image3").src = `product-images/${p.id}/image3.jpg`;

            document.getElementById("thumb-image1").addEventListener("click", () => {
                document.getElementById("image1").src = `product-images/${p.id}/image1.jpg`;
            });
            document.getElementById("thumb-image2").addEventListener("click", () => {
                document.getElementById("image1").src = `product-images/${p.id}/image2.jpg`;
            });
            document.getElementById("thumb-image3").addEventListener("click", () => {
                document.getElementById("image1").src = `product-images/${p.id}/image3.jpg`;
            });

            document.getElementById("product-title").innerText = p.title;
            document.getElementById("published-on").innerText = formatDate(p.created_at);
            document.getElementById("product-price").innerText = formatPrice(p.price);
            document.getElementById("product-stock").innerText = `${p.qty} Units`;
            document.getElementById("category-name").innerText = p.category.name;
            document.getElementById("product-description").innerText = p.description;

            if (json.productList) {
                console.log("Similar products loaded:", json.productList);
            }

        } catch (error) {
            console.error("Error loading product:", error);
            window.location = "index.html";
        }
    } else {
        window.location = "index.html";
    }
}

function formatDate(dateStr) {
    const d = new Date(dateStr);
    return d.toLocaleDateString("en-GB", {
        day: "numeric",
        month: "long",
        year: "numeric"
    });
}

function formatPrice(price) {
    return new Intl.NumberFormat("en-US", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(price);
}