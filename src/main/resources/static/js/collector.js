// collector.js — fetch collector jobs and accept orders

const BASE_URL = "http://localhost:8080";

async function getJson(url) {
  const res = await fetch(url);
  if (!res.ok) throw new Error("Request failed: " + res.status);
  return res.json();
}
async function postJson(url, body){
  const res = await fetch(url, {
    method: "POST",
    headers: {"Content-Type":"application/json"},
    body: JSON.stringify(body || {})
  });
  return res.json();
}

/* Load pending scraps for collector */
const pendingListContainer = document.getElementById("collectorPendingList");
if (pendingListContainer) {
  (async function loadPending() {
    const collectorId = localStorage.getItem("collectorId");
    if (!collectorId) {
      pendingListContainer.innerHTML = "<p>Please log in as collector.</p>";
      return;
    }

    try {
      // If backend exposes a collector-specific scrap list we use /api/scrap/collector/{collectorId}
      const data = await getJson(`${BASE_URL}/api/scrap/collector/${encodeURIComponent(collectorId)}`);
      const items = Array.isArray(data) ? data : (data.items || []);
      if (!items.length) {
        pendingListContainer.innerHTML = "<p>No pending scrap requests.</p>";
        return;
      }

      pendingListContainer.innerHTML = items.map(s => {
        const id = s.id || s.scrapId || "";
        const addr = s.address || s.pickupAddress || "";
        const type = s.type || "";
        const weight = s.weight || "";
        const status = s.status || "pending";
        return `
          <div class="pending-item" data-id="${id}">
            <div><strong>ID:</strong> ${id}</div>
            <div><strong>Type:</strong> ${type} &nbsp;<strong>Weight:</strong> ${weight}</div>
            <div><strong>Address:</strong> ${addr}</div>
            <div><strong>Status:</strong> ${status}</div>
            <button class="accept-btn" data-id="${id}">Accept</button>
          </div>`;
      }).join("");
    } catch (err) {
      console.error("Load pending error:", err);
      pendingListContainer.innerHTML = "<p>Error fetching pending list. See console.</p>";
    }
  })();
}

/* Delegate click to accept buttons */
document.addEventListener("click", async (ev) => {
  if (!ev.target.matches || !ev.target.matches(".accept-btn")) return;
  const scrapId = ev.target.getAttribute("data-id");
  const collectorId = localStorage.getItem("collectorId");
  if (!collectorId) return alert("Please log in as collector to accept orders.");
  if (!scrapId) return alert("Invalid scrap id.");

  if (!confirm("Accept this scrap order?")) return;
  try {
    const data = await postJson(`${BASE_URL}/api/scrap/accept/${encodeURIComponent(scrapId)}/collector/${encodeURIComponent(collectorId)}`, {});
    console.log("Accept response:", data);
    if (data && (data.success || data.accepted)) {
      alert("Accepted successfully");
      // simple refresh
      window.location.reload();
    } else {
      alert(data.message || "Failed to accept order.");
    }
  } catch (err) {
    console.error("Accept error:", err);
    alert("Error accepting order (see console).");
  }
});
