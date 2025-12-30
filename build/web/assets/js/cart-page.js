async function loadCartItems() {
    try {
        const response = await fetch("LoadCartItems");
        const json = await response.json();

        if (response.ok && json.status) {
            const cart_item_container = document.getElementById("cart-item-container");
            cart_item_container.innerHTML = "";

            json.cartItems.forEach(cart => {
                const product = cart.product;
                const qty = Number(cart.qty);
                const availableQty = Number(product.qty);
                const price = product.discountedPrice || product.price;
                const subtotal = price * qty;
                
                console.log(availableQty);
                console.log(qty);

                const isOutOfStock = qty > availableQty;
                const checkboxDisabledAttr = isOutOfStock ? 'disabled' : '';
                const checkboxTooltip = isOutOfStock ? 'Not enough stock available' : 'Select item';

                const tr = document.createElement("tr");
                if (isOutOfStock) {
                    tr.classList.add("out-of-stock-row");
                }

                tr.innerHTML = `
                  <td style="text-align: center; padding: 12px;">
                    <input type="checkbox" class="select-item" data-product-id="${product.id}" 
                           style="width: 18px; height: 18px; cursor: pointer;"
                           ${checkboxDisabledAttr} title="${checkboxTooltip}">
                  </td>

                  <td style="text-align: center; padding: 12px;">
                    <a href="product-details.html?id=${product.id}">
                      <img src="product-images/${product.id}/image1.jpg" alt="${product.title}"
                           style="width: 60px; height: 60px; border-radius: 8px; object-fit: cover; border: 1px solid #ccc; box-shadow: 0 2px 5px rgba(0,0,0,0.1);">
                    </a>
                  </td>

                  <td style="padding: 12px; font-family: 'Segoe UI', sans-serif; font-size: 15px; color: #333; font-weight: 500;">
                    <a href="single-product.html?id=${product.id}" style="text-decoration: none; color: #2a2a2a;">
                      ${product.title}
                    </a>
                  </td>

                  <td style="padding: 12px; color: #555; font-size: 14px;">
                    Rs. ${price.toFixed(2)}
                  </td>

                  <td style="padding: 12px; text-align: center;">
                    <div style="display: inline-block; border: 1px solid #ccc; border-radius: 5px; padding: 4px 8px; min-width: 50px; font-size: 14px; background-color: #f8f8f8;">
                      ${qty.toString().padStart(2, '0')}
                    </div>
                  </td>

                  <td style="padding: 12px; font-weight: bold; color: #28a745;">
                    Rs. ${subtotal.toFixed(2)}
                  </td>

                  <td style="padding: 12px; text-align: center;">
                    <a href="#" class="edit-item" data-product-id="${product.id}" title="Edit Quantity"
                       style="margin-right: 10px; color: #007bff; text-decoration: none;">
                      <i class="fa fa-pencil"></i>
                    </a>
                    <button 
                      onclick="deleteCartItem('${product.id}')" 
                      title="Remove from Cart" 
                      style="background: none; border: none; color: #dc3545; cursor: pointer; font-size: 16px;" type="button">
                      <i class="fa fa-times">X</i>
                    </button>
                  </td>
                `;

                cart_item_container.appendChild(tr);
            });

            addCartActionListeners();
            addCheckboxListeners();
        } else {
             Swal.fire({
            toast: true,
            position: 'top-end',
            icon: 'error',
            title: json.message || "Failed to load cart items.",
            showConfirmButton: false,
            timer: 3000,
            timerProgressBar: true
        });
        }
    } catch (error) {
         Swal.fire({
        toast: true,
        position: 'top-end',
        icon: 'error',
        title: 'Cart Items loading failed...',
        showConfirmButton: false,
        timer: 3000,
        timerProgressBar: true
        });
        console.error(error);
    }
}



function addCartActionListeners() {
    document.querySelectorAll(".delete-item").forEach(btn => {
        btn.addEventListener("click", async e => {
            e.preventDefault();
            const productId = btn.dataset.productId;

            const confirm = await Swal.fire({
                icon: 'warning',
                title: 'Are you sure?',
                text: "Do you want to remove this product from your cart?",
                showCancelButton: true,
                confirmButtonColor: '#d33',
                cancelButtonColor: '#aaa',
                confirmButtonText: 'Yes, remove it!',
            });

            if (confirm.isConfirmed) {
                try {
                    const response = await fetch('DeleteFromCart', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/x-www-form-urlencoded'
                        },
                        body: `productId=${encodeURIComponent(productId)}`
                    });

                    const result = await response.json();

                    if (result.status) {
                        Swal.fire({
                            icon: 'success',
                            title: 'Removed!',
                            text: result.message,
                            timer: 1500,
                            showConfirmButton: false
                        });
                        loadCartItems(); 
                    } else {
                        Swal.fire('Error', result.message, 'error');
                    }
                } catch (error) {
                    console.error(error);
                    Swal.fire('Error', 'Something went wrong while deleting.', 'error');
                }
            }
        });
    });


    document.querySelectorAll(".edit-item").forEach(btn => {
        btn.addEventListener("click", e => {
            e.preventDefault();
            const productId = btn.dataset.productId;
            Swal.fire('Edit clicked for product ID: ' + productId);
        });
    });
}


function addCheckboxListeners() {
    document.querySelectorAll('.select-item').forEach(checkbox => {
        checkbox.addEventListener('change', updateCartTotal);
    });
}


function updateCartTotal() {
    let totalAmount = 0;
    const cartRows = document.querySelectorAll('#cart-item-container tr');

    cartRows.forEach(row => {
        const checkbox = row.querySelector('.select-item');
        if (checkbox && checkbox.checked) {
            const subtotalTd = row.children[5];
            if (subtotalTd) {
                const subtotalText = subtotalTd.textContent || "";
                
                const cleanText = subtotalText.replace(/Rs\.?\s*/i, "").trim();
                const subtotalNum = parseFloat(cleanText);
                if (!isNaN(subtotalNum)) {
                    totalAmount += subtotalNum;
                }
            }
        }
    });

    const totalSpan = document.querySelector('#total span');
    if (totalSpan) {
        totalSpan.textContent = `Rs ${totalAmount.toFixed(2)}`;
    }
}

document.getElementById('select-all').addEventListener('change', function () {
    const checked = this.checked;
    document.querySelectorAll('.select-item').forEach(cb => {
        cb.checked = checked;
    });
    updateCartTotal(); 
});



const standardCheckbox = document.getElementById('standardCheckBox');
const expressCheckbox = document.getElementById('expressCheckbox');

function handleShippingCheckboxChange(e) {
    if (e.target === standardCheckbox && standardCheckbox.checked) {
        expressCheckbox.checked = false;
    } else if (e.target === expressCheckbox && expressCheckbox.checked) {
        standardCheckbox.checked = false;
    }
    updateGrandTotal();
}

standardCheckbox.addEventListener('change', handleShippingCheckboxChange);
expressCheckbox.addEventListener('change', handleShippingCheckboxChange);

function updateGrandTotal() {
    const totalSpan = document.getElementById('total');
    const grandTotalSpan = document.getElementById('grandTotal');

    let productTotalText = totalSpan.textContent || "0";
    productTotalText = productTotalText.replace(/[^0-9.-]+/g, "");
    const productTotal = parseFloat(productTotalText) || 0;

    let shippingCost = 0;
    if (standardCheckbox.checked) {
        const standardCostSpan = document.getElementById('standardCost');
        let standardCostText = standardCostSpan.textContent || "0";
        standardCostText = standardCostText.replace(/[^0-9.-]+/g, "");
        shippingCost = parseFloat(standardCostText) || 0;
    } else if (expressCheckbox.checked) {
        const expressCostSpan = document.getElementById('expressCost');
        let expressCostText = expressCostSpan.textContent || "0";
        expressCostText = expressCostText.replace(/[^0-9.-]+/g, "");
        shippingCost = parseFloat(expressCostText) || 0;
    }

    const grandTotal = productTotal + shippingCost;

    grandTotalSpan.textContent = `Rs ${grandTotal.toFixed(2)}`;
}

updateGrandTotal();

function deleteCartItem(productId) {
    Swal.fire({
        title: 'Are you sure?',
        text: "Do you want to remove this item from your cart?",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Yes, remove it!'
    }).then((result) => {
        if (result.isConfirmed) {
            fetch('RemoveFromCart', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: `prId=${encodeURIComponent(productId)}`
            })
            .then(response => response.json())
            .then(data => {
                if (data.status) {
                   
                    const row = document.querySelector(`[data-product-id="${productId}"]`);
                    if (row) row.remove();

                    Swal.fire({
                        title: 'Removed!',
                        text: data.message,
                        icon: 'success',
                        timer: 1500,
                        showConfirmButton: false
                    }).then(() => {
                        
                        window.location.href = "cart-page.html";
                    });

                } else {
                    Swal.fire('Error!', data.message, 'error');
                }
            })
            .catch(error => {
                Swal.fire('Error!', 'Error removing item: ' + error, 'error');
            });
        }
    });
}



    async function loadData() {
        await getCityData();
        await getUserData();
        await loadSavedAddresses();
    }

    async function getUserData() {
        
        try {
            const response = await fetch("MyAccount");
            
            if (!response.ok) throw new Error("Failed to fetch user data");
            
            const json = await response.json();

            document.getElementById("firstName").value = json.firstName || "";
            document.getElementById("lastName").value = json.lastName || "";

            const addressList = json.addressList;
            if (Array.isArray(addressList) && addressList.length > 0) {
                const last = addressList[addressList.length - 1]; 
                document.getElementById("lineOne").value = last.lineOne || "";
                document.getElementById("lineTwo").value = last.lineTwo || "";
                document.getElementById("postalCode").value = last.postalCode || "";
                document.getElementById("citySelect").value = last.city?.id || "0";
            }

        } catch (error) {
            console.error("Error loading user data:", error);
        }
    }

    async function getCityData() {
        
        try {
            const response = await fetch("CityData");
            if (!response.ok) throw new Error("Failed to fetch city data");

            const cities = await response.json();
            const citySelect = document.getElementById("citySelect");
            citySelect.innerHTML = `<option value="0">Select City</option>`;
            cities.forEach(city => {
                const option = document.createElement("option");
                option.value = city.id;
                option.textContent = city.name;
                citySelect.appendChild(option);
            });
        } catch (error) {
            console.error("Error loading city data:", error);
        }
    }


async function loadSavedAddresses() {
    try {
        const response = await fetch("LoadUserAddresses");
        
        if (!response.ok) throw new Error("Failed to load addresses");

        const addresses = await response.json();
        const tbody = document.getElementById("addressTableBody");
        tbody.innerHTML = "";

        addresses.forEach(addr => {
            const tr = document.createElement("tr");

            tr.setAttribute("data-line1", addr.line1);
            tr.setAttribute("data-line2", addr.line2);
            tr.setAttribute("data-postalcode", addr.postalCode);
            tr.setAttribute("data-city", addr.city);

            tr.setAttribute("style", "cursor:pointer; transition: background 0.2s;");
            tr.addEventListener("click", function () {
                document.getElementById("lineOne").value = this.dataset.line1;
                document.getElementById("lineTwo").value = this.dataset.line2;
                document.getElementById("postalCode").value = this.dataset.postalcode;

                const citySelect = document.getElementById("citySelect");
                const cityOptions = Array.from(citySelect.options);
                const match = cityOptions.find(opt => opt.text.trim().toLowerCase() === this.dataset.city.trim().toLowerCase());
                citySelect.value = match ? match.value : "0";
            });

            const td = document.createElement("td");
            td.textContent = `${addr.line1}, ${addr.line2}, ${addr.city} (${addr.postalCode})`;
            tr.appendChild(td);
            tbody.appendChild(tr);
            
        });
    } catch (error) {
        console.error("Address Load Error:", error);
    }
}


document.getElementById("sameAddress").addEventListener("change", () => {
    document.getElementById("addressTableContainer").style.display = "none";
});

document.getElementById("differentAddress").addEventListener("change", () => {
    loadSavedAddresses();
    document.getElementById("addressTableContainer").style.display = "block";
});


async function handlecheckout() {
    
    checkUserSession();
   

    const firstName = document.getElementById("firstName").value.trim();
    const lastName = document.getElementById("lastName").value.trim();
    const lineOne = document.getElementById("lineOne").value.trim();
    const lineTwo = document.getElementById("lineTwo").value.trim();
    const postalCode = document.getElementById("postalCode").value.trim();
    const cityId = document.getElementById("citySelect").value;
    const cityName = document.getElementById("citySelect").selectedOptions[0].textContent;
    
            if (!firstName) {
           Swal.fire({
               icon: 'warning',
               title: 'Missing First Name',
               text: 'First name is required.'
           });
           return;
       }

       if (!lastName) {
           Swal.fire({
               icon: 'warning',
               title: 'Missing Last Name',
               text: 'Last name is required.'
           });
           return;
       }

       if (!lineOne) {
           Swal.fire({
               icon: 'warning',
               title: 'Missing Address',
               text: 'Address Line 1 is required.'
           });
           return;
       }

       if (!lineTwo) {
           Swal.fire({
               icon: 'warning',
               title: 'Missing Address',
               text: 'Address Line 2 is required.'
           });
           return;
       }

       if (!postalCode) {
           Swal.fire({
               icon: 'warning',
               title: 'Missing Postal Code',
               text: 'Postal code is required.'
           });
           return;
       }

       if (!cityId || cityId === "0") {
           Swal.fire({
               icon: 'warning',
               title: 'Missing City',
               text: 'Please select a city.'
           });
           return;
       }

    // Get shipping option and costs
    let shippingMethod = null;
    let shippingCost = 0;

    if (document.getElementById("standardCheckBox").checked) {
        shippingMethod = "Standard";
        const match = document.getElementById("standardCost").textContent.match(/\d+(\.\d+)?/);
        shippingCost = match ? parseFloat(match[0]) : 0;
    } else if (document.getElementById("expressCheckbox").checked) {
        shippingMethod = "Express";
        const match = document.getElementById("expressCost").textContent.match(/\d+(\.\d+)?/);
        shippingCost = match ? parseFloat(match[0]) : 0;
    }

    // Collect selected products and quantities
    const selectedProducts = [];
    document.querySelectorAll('.select-item').forEach(checkbox => {
        if (checkbox.checked) {
            const productId = checkbox.getAttribute('data-product-id');
            const row = checkbox.closest('tr');
            const qtyDiv = row.querySelector('td:nth-child(5) div');
            let qty = 0;
            if (qtyDiv) qty = parseInt(qtyDiv.textContent.trim(), 10);
            selectedProducts.push({ productId, qty });
        }
    });

    const totalAmount = parseFloat(document.getElementById("total").textContent.replace(/[^0-9.]/g, ''));
    const grandTotal = parseFloat(document.getElementById("grandTotal").textContent.replace(/[^0-9.]/g, ''));

    if (selectedProducts.length === 0 || totalAmount === 0) {
        Swal.fire({ icon: 'warning', title: 'No Products Selected', text: 'Please select at least one product from your cart.' });
        return;
    }
    if (!shippingMethod || grandTotal === 0) {
        Swal.fire({ icon: 'warning', title: 'Shipping Method Missing', text: 'Please select a shipping method before checking out.' });
        return;
    }

    const orderId = "ORDER_" + Date.now();

    const hashResponse = await fetch("GenerateHash", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `orderId=${orderId}&amount=${grandTotal.toFixed(2)}&currency=LKR`
    });

    if (!hashResponse.ok) {
        Swal.fire("Error", "Failed to generate payment hash.", "error");
        return;
    }

    const hashData = await hashResponse.json();

    const payment = {
        sandbox: true,
        merchant_id: "1225074",  
        return_url: "index.html",
        cancel_url: "cart.html",
        notify_url: "https://yourdomain.com/payhere-notify",
        order_id: orderId,
        items: "Your Order",
        amount: grandTotal.toFixed(2),
        currency: "LKR",
        first_name: firstName,
        last_name: lastName,
        email: "maalikhassan132@example.com",  
        phone: "0772779386",       
        address: `${lineOne} ${lineTwo}`,
        city: cityName,
        country: "Sri Lanka",
        hash: hashData.hash
    };


    payhere.onCompleted = async function(completedOrderId) {
        console.log("Payment completed: ", completedOrderId);

       
        const formData = new URLSearchParams();
        formData.append("firstName", firstName);
        formData.append("lastName", lastName);
        formData.append("lineOne", lineOne);
        formData.append("lineTwo", lineTwo);
        formData.append("postalCode", postalCode);
        formData.append("cityId", cityId);
        formData.append("shippingType", shippingMethod.toLowerCase());  // you can adjust as needed
        formData.append("shippingMethod", shippingMethod);
        formData.append("shippingCost", shippingCost.toString());
        formData.append("totalAmount", totalAmount.toFixed(2));
        formData.append("grandTotal", grandTotal.toFixed(2));
        formData.append("orderId", completedOrderId);
        formData.append("products", JSON.stringify(selectedProducts));  // JSON string of products

        const response = await fetch("Checkout", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: formData.toString()
        });

        const json = await response.json();

        if (json.status) {
            Swal.fire("Success", json.message, "success").then(() => window.location.href = "cart-page.html");
            
        } else {
            Swal.fire("Error", json.message || "Something went wrong after payment", "error");
        }
    };

    payhere.onDismissed = function() {
        Swal.fire("Info", "Payment was canceled by the user.", "info");
        
    };

    payhere.onError = function(error) {
        Swal.fire("Error", "Payment failed: " + error, "error");
    };

    // Start PayHere payment
    payhere.startPayment(payment);
}

function refresh() {
    const container = document.getElementById("cart-item-container");
    
    // Optional: Show loading spinner
    container.innerHTML = `
      <tr>
        <td colspan="7" class="text-center py-4">
          <div class="spinner-border text-secondary" role="status">
            <span class="visually-hidden">Loading...</span>
          </div>
        </td>
      </tr>
    `;

    // Optionally scroll to top
    window.scrollTo({ top: 0, behavior: 'smooth' });

    // Force reload
    setTimeout(() => {
        loadCartItems(); // your async loader
    }, 300); // small delay to show spinner
}


async function checkUserSession() {
    const response = await fetch("CheckSession");
    const data = await response.json();

    if (data.loggedIn) {
        console.log("User is logged in.");
    } else {
        console.log("User is not logged in.");
        window.location.href = "sign-in.html";
    }
}
