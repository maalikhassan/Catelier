function goToProduct(id) {
  window.location.href = `single-product.html?id=${id}`;
}

async function loadProducts(page = 1) {
  const container = document.getElementById("featured-product-row");
  const pagination = document.getElementById("pagination-container");
  container.innerHTML = `<p>Loading products...</p>`;
  pagination.innerHTML = "";

  try {
    const res = await fetch(`LoadAllProducts?page=${page}`);
    const json = await res.json();

    if (!json.status || !json.products || json.products.length === 0) {
      container.innerHTML = "<p class='text-danger'>No products found.</p>";
      return;
    }

    const products = json.products;
    const total = json.total;
    const perPage = json.perPage;
    const currentPage = json.currentPage;
    const totalPages = Math.ceil(total / perPage);

    let html = "";
    products.forEach(product => {
      html += `
        <div class="col-lg-3 col-md-6">
          <div class="card product-card h-100 p-3">
            <a href="javascript:void(0);" onclick="goToProduct(${product.id})">
              <img src="product-images/${product.id}/image1.jpg"
                   class="card-img-top rounded"
                   alt="Product Image"
                   onerror="this.onerror=null; this.src='https://placehold.co/300x300/eee/ccc?text=Product';">
            </a>
            <div class="card-body text-center d-flex flex-column">
              <h3 class="card-title fs-5 mt-3">
                <a href="javascript:void(0);" onclick="goToProduct(${product.id})"
                   class="text-dark text-decoration-none">${product.title}</a>
              </h3>
              <p class="card-text text-primary fs-5 fw-bold mt-auto">Rs. ${parseFloat(product.price).toFixed(2)}</p>
              <a href="#" class="btn btn-outline-dark mt-3">View</a>
            </div>
          </div>
        </div>
      `;
    });

    container.innerHTML = html;

    let pagHTML = "";
    for (let i = 1; i <= totalPages; i++) {
      pagHTML += `
        <li class="page-item ${i === currentPage ? 'active' : ''}">
          <a class="page-link" href="javascript:void(0);" onclick="loadProducts(${i})">${i}</a>
        </li>
      `;
    }
    pagination.innerHTML = pagHTML;

  } catch (error) {
    container.innerHTML = `<p class='text-danger'>Error loading products: ${error.message}</p>`;
  }
}

window.addEventListener("load", () => loadProducts(1));

async function searchProducts(keyword) {
  const container = document.getElementById("featured-product-row");
  const pagination = document.getElementById("pagination-container");
  container.innerHTML = `<p>Searching...</p>`;
  pagination.innerHTML = "";

  try {
    const res = await fetch(`SearchProducts?query=${encodeURIComponent(keyword)}`);
    const json = await res.json();

    if (!json.status || !json.products || json.products.length === 0) {
      container.innerHTML = "<p class='text-danger'>No matching products found.</p>";
      return;
    }

    let html = "";
    json.products.forEach(product => {
      html += `
        <div class="col-lg-3 col-md-6">
          <div class="card product-card h-100 p-3">
            <a href="javascript:void(0);" onclick="goToProduct(${product.id})">
              <img src="product-images/${product.id}/image1.jpg"
                   class="card-img-top rounded"
                   alt="Product Image"
                   onerror="this.onerror=null; this.src='https://placehold.co/300x300/eee/ccc?text=Product';">
            </a>
            <div class="card-body text-center d-flex flex-column">
              <h3 class="card-title fs-5 mt-3">
                <a href="javascript:void(0);" onclick="goToProduct(${product.id})"
                   class="text-dark text-decoration-none">${product.title}</a>
              </h3>
              <p class="card-text text-primary fs-5 fw-bold mt-auto">Rs. ${parseFloat(product.price).toFixed(2)}</p>
              <a href="#" class="btn btn-outline-dark mt-3">View</a>
            </div>
          </div>
        </div>
      `;
    });

    container.innerHTML = html;

  } catch (error) {
    container.innerHTML = `<p class='text-danger'>Search failed: ${error.message}</p>`;
  }
}

document.getElementById("search").addEventListener("input", function () {
  const keyword = this.value.trim();
  if (keyword.length >= 2) {
    searchProducts(keyword);
  } else {
    loadProducts(1); 
  }
});

async function loadProducts(page = 1) {
  const container = document.getElementById("featured-product-row");
  const pagination = document.getElementById("pagination-container");

  const sort = document.getElementById("sort-selector").value;
  const categoryId = document.getElementById("category-selector").value;

  container.innerHTML = `<p>Loading products...</p>`;
  pagination.innerHTML = "";

  try {
    let url = `ProductListServlet?page=${page}`;
    if (sort) url += `&sort=${encodeURIComponent(sort)}`;
    if (categoryId) url += `&categoryId=${encodeURIComponent(categoryId)}`;

    const res = await fetch(url);
    const json = await res.json();

    if (!json.status || !json.products || json.products.length === 0) {
      container.innerHTML = "<p class='text-danger'>No products found.</p>";
      return;
    }

    const products = json.products;
    const total = json.total;
    const perPage = json.perPage;
    const currentPage = json.currentPage;
    const totalPages = Math.ceil(total / perPage);

    let html = "";
    products.forEach(product => {
      html += `
        <div class="col-lg-3 col-md-6">
          <div class="card product-card h-100 p-3">
            <a href="single-product.html?id=${product.id}">
              <img src="product-images/${product.id}/image1.jpg"
                   class="card-img-top rounded"
                   alt="Product Image"
                   onerror="this.onerror=null; this.src='https://placehold.co/300x300/eee/ccc?text=Product';">
            </a>
            <div class="card-body text-center d-flex flex-column">
              <h3 class="card-title fs-5 mt-3">
                <a href="single-product.html?id=${product.id}"
                   class="text-dark text-decoration-none">${product.title}</a>
              </h3>
              <p class="card-text text-primary fs-5 fw-bold mt-auto">Rs. ${parseFloat(product.price).toFixed(2)}</p>
              <a href="#" class="btn btn-outline-dark mt-3">View</a>
            </div>
          </div>
        </div>
      `;
    });

    container.innerHTML = html;

    let pagHTML = "";
    for (let i = 1; i <= totalPages; i++) {
      pagHTML += `
        <li class="page-item ${i === currentPage ? 'active' : ''}">
          <a class="page-link" href="javascript:void(0);" onclick="loadProducts(${i})">${i}</a>
        </li>
      `;
    }
    pagination.innerHTML = pagHTML;

  } catch (error) {
    container.innerHTML = `<p class='text-danger'>Error loading products: ${error.message}</p>`;
  }
}


window.addEventListener("DOMContentLoaded", () => {
  loadProducts(1);
});
