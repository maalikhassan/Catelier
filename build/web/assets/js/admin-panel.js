let currentUpdateProductId = null;

async function loadProductTable() {
    try {
        const response = await fetch("LoadAllProductsToUpdate");
        const json = await response.json();

        if (json.status) {
            const tbody = document.querySelector("#products-section table tbody");
            tbody.innerHTML = "";

            json.products.forEach(product => {
                const row = document.createElement("tr");
                row.innerHTML = `
                    <td><img src="product-images/${product.id}/image1.jpg" class="rounded" width="60" alt="product"></td>
                    <td>${product.name}</td>
                    <td>${product.category}</td>
                    <td>Rs.${product.price.toFixed(2)}</td>
                    <td>${product.qty}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-secondary" data-bs-toggle="modal" data-bs-target="#updateProductModal" onclick='populateUpdateModal(${JSON.stringify(product)})'>
                            <i class="bi bi-pencil-fill"></i>
                        </button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        }
    } catch (err) {
        console.error("Failed to load products", err);
    }
}

function populateUpdateModal(product) {
    currentUpdateProductId = product.id;
    document.getElementById("name").value = product.name;
    document.getElementById("description").value = product.description;
    document.getElementById("prc").value = product.price;
    document.getElementById("qty").value = product.qty;
    document.getElementById("pc").value = product.categoryId || "";

    document.getElementById("imgPreview1").src = `product-images/${product.id}/image1.jpg?${Date.now()}`;
    document.getElementById("imgPreview2").src = `product-images/${product.id}/image2.jpg?${Date.now()}`;
    document.getElementById("imgPreview3").src = `product-images/${product.id}/image3.jpg?${Date.now()}`;
}



async function updateProductDetails() {
    const form = new FormData();
    form.append("id", currentUpdateProductId);
    form.append("name", document.getElementById("name").value.trim());
    form.append("description", document.getElementById("description").value.trim());
    form.append("price", document.getElementById("prc").value.trim());
    form.append("qty", document.getElementById("qty").value.trim());
    form.append("categoryId", document.getElementById("pc").value);

    try {
        const response = await fetch("UpdateProduct", {
            method: "POST",
            body: form
        });
        const json = await response.json();

        if (json.status) {
            Swal.fire("Updated", "Product updated successfully!", "success").then(() => {
                const modal = bootstrap.Modal.getInstance(document.getElementById("updateProductModal"));
                if (modal) modal.hide();
                loadProductTable();
            });
        } else {
            Swal.fire("Error", json.message, "error");
        }
    } catch (e) {
        console.error("Update failed", e);
        Swal.fire("Error", "Update failed due to network error.", "error");
    }
}




window.onload = () => {
    loadProductDataToUpdate();
    loadProductData();
    loadProductTable();
    loadUserTable();
    loadOrders();
    loadUserSignupChart();
  
    previewImage("image1", "imgPreview1");
    previewImage("image2", "imgPreview2");
    previewImage("image3", "imgPreview3");
};


async function loadProductDataToUpdate() {
    try {
        const response = await fetch("LoadProductData");

        if (response.ok) {
            const json = await response.json();
            if (json.status) {

                const categorySelect = document.getElementById("pc");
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

function previewImage(inputId, previewId) {
    const input = document.getElementById(inputId);
    const preview = document.getElementById(previewId);

    input.addEventListener("change", () => {
        const file = input.files[0];
        if (file) {
            const reader = new FileReader();
            reader.onload = (e) => {
                preview.src = e.target.result;
            };
            reader.readAsDataURL(file);
        } else {
            preview.src = ""; 
        }
    });
}


async function loadUserTable() {
  try {
    const res = await fetch("LoadAllUsers");  
    const json = await res.json();

    if (json.status) {
      const tbody = document.getElementById("userTableBody");
      tbody.innerHTML = "";

      json.users.forEach(user => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
          <td>#${user.id}</td>
          <td>${user.first_name} ${user.last_name}</td>
          <td>${user.email}</td>
          <td>${user.created_at}</td>
          <td>
            <button class="btn btn-sm btn-outline-secondary" onclick="loadUserDetails(${user.id})">
              <i class="bi bi-eye-fill"></i> View
            </button>
          </td>
        `;
        tbody.appendChild(tr);
      });
    } else {
      Swal.fire("Error", "Failed to load users.", "error");
    }
  } catch (err) {
    console.error(err);
    Swal.fire("Error", "Network error while loading users.", "error");
  }
}


async function loadUserDetails(userId) {
  try {
    const res = await fetch("LoadUserDetails?id=" + userId);
    const json = await res.json();

    if (json.status) {
      const user = json.user;
      const addresses = json.addresses;
      const orderCount = json.totalOrders;

    
      document.getElementById("userFullName").textContent = `${user.first_name} ${user.last_name}`;
      document.getElementById("userEmail").textContent = user.email;
      document.getElementById("userRegistered").textContent = user.created_at;
      document.getElementById("userOrderCount").textContent = orderCount;

      const addressList = document.getElementById("userAddresses");
      addressList.innerHTML = "";
      addresses.forEach(addr => {
        const li = document.createElement("li");
        li.className = "list-group-item";
        li.textContent = `${addr.lineOne}, ${addr.lineTwo}, ${addr.city}, ${addr.postalCode}`;
        addressList.appendChild(li);
      });

      new bootstrap.Modal(document.getElementById("viewUserModal")).show();
    } else {
      Swal.fire("Error", json.message, "error");
    }
  } catch (err) {
    console.error(err);
    Swal.fire("Error", "Failed to load user details.", "error");
  }
}

function printUserReport() {
  const content = document.getElementById("user-report-content").innerHTML;
  const printWindow = window.open("", "_blank");
  printWindow.document.write(`
    <html>
      <head>
        <title>User Report</title>
        <style>
          body { font-family: Arial, sans-serif; padding: 20px; }
          h5 { margin-bottom: 20px; }
          ul { padding-left: 20px; }
          .list-group-item { margin-bottom: 5px; }
        </style>
      </head>
      <body onload="window.print(); window.close();">
        ${content}
      </body>
    </html>
  `);
  printWindow.document.close();
}

let allStatuses = [];

async function loadOrders() {
  try {
    const res = await fetch("LoadAllOrders");
    const data = await res.json();

    allStatuses = data.statusList; 

    const tbody = document.getElementById("ordersTableBody");
    tbody.innerHTML = "";

    data.orders.forEach(order => {
      const statusOptions = allStatuses.map(
        s => `<option value="${s.id}" ${s.value === order.status ? "selected" : ""}>${s.value}</option>`
      ).join("");

      const tr = document.createElement("tr");
      tr.innerHTML = `
        <td>#${order.id}</td>
        <td>${order.customerName}</td>
        <td>${new Date(order.createdAt).toLocaleDateString()}</td>
        <td>Rs.${order.total.toFixed(2)}</td>
        <td>
          <select class="form-select form-select-sm" onchange="updateOrderStatus(${order.id}, this.value)">
            ${statusOptions}
          </select>
        </td>
        <td>
          <button class="btn btn-sm btn-outline-secondary" onclick='viewOrder(${JSON.stringify(order)})'>
            <i class="bi bi-eye-fill"></i> View
          </button>
        </td>
      `;
      tbody.appendChild(tr);
    });
  } catch (error) {
    console.error("Failed to load orders", error);
    Swal.fire("Error", "Failed to load orders", "error");
  }
}

function viewOrder(order) {
  document.getElementById("orderCustomerName").textContent = order.customerName;
  document.getElementById("orderDate").textContent = new Date(order.createdAt).toLocaleDateString();
  document.getElementById("orderStatus").textContent = order.status;
  document.getElementById("orderTotal").textContent = "Rs." + order.total.toFixed(2);

  const itemList = document.getElementById("orderItemsList");
  itemList.innerHTML = "";

  order.items.forEach((item, index) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${index + 1}</td>
      <td>${item.productTitle}</td>
      <td class="text-end">${item.qty}</td>
    `;
    itemList.appendChild(tr);
  });

  const modalEl = document.getElementById("viewOrderModal");
  const modal = new bootstrap.Modal(modalEl);
  modal.show();
}


async function updateOrderStatus(orderId, statusId) {
  try {
    const res = await fetch("UpdateOrderStatus", {
      method: "POST",
      headers: {"Content-Type": "application/json"},
      body: JSON.stringify({orderId, statusId})
    });
    const result = await res.json();
    if (result.success) {
      Swal.fire("Updated", "Order status updated successfully", "success");
      loadOrders();
    } else {
      Swal.fire("Error", result.message || "Failed to update order status", "error");
    }
  } catch (error) {
    console.error("Error updating status", error);
    Swal.fire("Error", "Failed to update order status", "error");
  }
}

function printOrderReport() {
  const content = document.getElementById("order-report-content").innerHTML;
  const printWindow = window.open("", "_blank");

  printWindow.document.write(`
    <html>
      <head>
        <title>Catelier Order Report</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
        
        <style>
          body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            padding: 40px;
            color: #212121; /* dark gray text */
            background: #FFFFFF; /* clean white background */
            line-height: 1.6;
          }

          .report-header {
            border-bottom: 3px solid #FFC107; /* warm gold line */
            margin-bottom: 30px;
            padding-bottom: 10px;
          }

          .company-name {
            font-size: 1.8rem;
            font-weight: 700;
            color: #1A237E; /* navy blue */
            letter-spacing: 1.2px;
          }

          .report-title {
            font-size: 1.25rem;
            font-weight: 600;
            color: #283593; /* navy shade */
            margin-top: 5px;
          }

          .report-date {
            color: #555555;
            font-size: 0.9rem;
            margin-top: 2px;
          }

          table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 1rem;
            border: 1px solid #FFC107; /* warm gold border */
          }

          th, td {
            border: 1px solid #F3E5AB; /* light warm beige */
            padding: 0.6rem 0.75rem;
            vertical-align: middle;
          }

          th {
            background-color: #FFC107; /* warm gold header */
            color: #1A237E; /* navy text */
            font-weight: 700;
            text-align: left;
          }

          tbody tr:nth-child(even) {
            background-color: #FFF8E1; /* very light beige */
          }

          tbody tr:hover {
            background-color: #FFF3C4; /* subtle highlight */
          }

          .text-end {
            text-align: right;
          }

          .no-print {
            display: none;
          }

          .table-sm th, .table-sm td {
            padding: 0.3rem;
          }
        </style>
      </head>
      <body onload="window.print(); window.close();">
        <header class="report-header">
          <div class="company-name">Catelier</div>
          <div class="report-title">Order Report</div>
          <div class="report-date">Date: ${new Date().toLocaleDateString()}</div>
        </header>

        ${content}
      </body>
    </html>
  `);

  printWindow.document.close();
}
