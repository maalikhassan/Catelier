document.getElementById("sameAddress").addEventListener("change", () => {
  document.getElementById("addressTableContainer").style.display = "none";
});

document.getElementById("differentAddress").addEventListener("change", () => {
  loadSavedAddresses();
  document.getElementById("addressTableContainer").style.display = "block";
});

async function loadSavedAddresses() {
  try {
    const response = await fetch("LoadUserAddresses");
    if (!response.ok) throw new Error("Failed to load addresses");

    const addresses = await response.json();
    const tbody = document.getElementById("addressTableBody");
    tbody.innerHTML = "";

    addresses.forEach(addr => {
      const tr = document.createElement("tr");
      tr.setAttribute("style", "cursor:pointer; transition: background-color 0.2s ease;");
      tr.dataset.line1 = addr.line1;
      tr.dataset.line2 = addr.line2;
      tr.dataset.postalcode = addr.postalCode;
      tr.dataset.city = addr.city;

      tr.innerHTML = `<td>${addr.line1}, ${addr.line2}, ${addr.city} (${addr.postalCode})</td>`;

      tr.addEventListener("click", () => {
        document.getElementById("line-one").value = tr.dataset.line1;
        document.getElementById("line-two").value = tr.dataset.line2;
        document.getElementById("postal-code").value = tr.dataset.postalcode;

        const citySelect = document.getElementById("city-select");
        const match = Array.from(citySelect.options).find(opt =>
          opt.text.trim().toLowerCase() === tr.dataset.city.trim().toLowerCase()
        );
        citySelect.value = match ? match.value : "0";
        Array.from(tbody.children).forEach(row => row.classList.remove("table-active"));
        tr.classList.add("table-active");
      });

      tbody.appendChild(tr);
    });
  } catch (err) {
    console.error("Address Load Error:", err);
  }
}
