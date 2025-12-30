window.addEventListener("DOMContentLoaded", loadOrderHistory);

async function loadOrderHistory() {
  try {
    const res = await fetch("OrderHistory");
    const json = await res.json();

    if (!json.status || !json.orders) {
      Swal.fire("Info", json.message || "No order history found.", "info");
      return;
    }

    const tbody = document.getElementById("order-history-body");
    tbody.innerHTML = "";

    json.orders.forEach(order => {
      const row = document.createElement("tr");

      const itemsWithQty = order.items
        .map((item, index) => {
          const itemText = `<div>${item.title} (${item.qty})</div>`;
          return index < order.items.length - 1
            ? itemText + `<hr class="item-separator">`
            : itemText;
        })
        .join("");

      row.innerHTML = `
        <td>${order.orderId}</td>
        <td>${order.orderDate}</td>
        <td class="text-start">${itemsWithQty}</td>
        <td>${order.itemCount}</td>
        <td>${order.totalQty}</td>
        <td>${order.totalBeforeShipping.toFixed(2)}</td>
        <td>${order.shippingCost.toFixed(2)}</td>
        <td>${order.grossAmount.toFixed(2)}</td>
      `;

      tbody.appendChild(row);
    });

  } catch (err) {
    Swal.fire("Error", "Failed to load order history: " + err.message, "error");
  }
}
