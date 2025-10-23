// customer.js — handles scrap submission, dashboard data, rewards, and logout

const BASE_URL = window.location.origin; // dynamically matches backend

/* === Helper functions === */
async function getJson(url) {
  const res = await fetch(url);
  if (!res.ok) throw new Error(`Request failed: ${res.status}`);
  return res.json();
}

async function postJson(url, body) {
  const res = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
  });
  return res.json();
}

/* === Logout === */
function logout() {
  localStorage.removeItem("customerId");
  window.location.href = "/customer-login";
}

/* === Submit Scrap === */
const submitForm = document.getElementById("submitScrapForm");
if (submitForm) {
  submitForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const customerId = localStorage.getItem("customerId");
    if (!customerId) return alert("You must be logged in as a customer.");

    const materialType = document.getElementById("materialType").value.trim();
    const weightKg = document.getElementById("weightKg").value.trim();
    const address = document.getElementById("address").value.trim();
    const city = document.getElementById("city").value.trim();

    if (!materialType || !weightKg) return alert("Please fill all required fields.");

    try {
      const body = { customerId, materialType, weightKg, address, city };
      const data = await postJson(`${BASE_URL}/api/scrap/submit`, body);
      console.log("Scrap submitted:", data);

      const msg = document.getElementById("submitMessage");
      if (data?.success || data?.id) {
        msg.style.color = "green";
        msg.textContent = "Scrap submitted successfully!";
        loadDashboardData(); // refresh points and history
      } else {
        msg.style.color = "red";
        msg.textContent = data.message || "Failed to submit scrap.";
      }
    } catch (err) {
      console.error("Submit scrap error:", err);
      alert("Error submitting scrap (see console).");
    }
  });
}

/* === Load Dashboard Data === */
async function loadDashboardData() {
  const customerId = localStorage.getItem("customerId");
  if (!customerId) return;

  try {
    // 1️⃣ Load profile/points
    const profile = await getJson(`${BASE_URL}/api/customers/${customerId}`);
    document.getElementById("dashboardName").textContent =
      profile.name || "Customer";
    document.getElementById("ecoPoints").textContent =
      profile.ecoPoints || 0;
    document.getElementById("currentPoints").textContent =
      profile.ecoPoints || 0;

    // 2️⃣ Load scrap history
    const history = await getJson(
      `${BASE_URL}/api/scrap/customer/${encodeURIComponent(customerId)}`
    );
    const historyContainer = document.getElementById("historyContainer");
    if (Array.isArray(history) && history.length) {
      historyContainer.innerHTML = history
        .map(
          (item) => `
        <div class="scrap-item">
          <strong>${item.materialType}</strong> — ${item.weightKg} kg — 
          <em>${item.status || "Pending"}</em>
        </div>`
        )
        .join("");
    } else {
      historyContainer.innerHTML = "<p>No scrap history found.</p>";
    }

    // 3️⃣ Load leaderboard
    const leaderboard = await getJson(`${BASE_URL}/api/leaderboard`);
    const leaderboardContainer = document.getElementById("leaderboardContainer");
    if (Array.isArray(leaderboard) && leaderboard.length) {
      leaderboardContainer.innerHTML = leaderboard
        .map(
          (u, i) =>
            `<div>${i + 1}. ${u.name || "User"} — ${u.points || 0} pts</div>`
        )
        .join("");
    } else {
      leaderboardContainer.innerHTML = "<p>No leaderboard data yet.</p>";
    }

    // 4️⃣ Reward visibility
    const redeemBtn = document.getElementById("redeemBtn");
    if (profile.ecoPoints >= 100) redeemBtn.style.display = "block";
  } catch (err) {
    console.error("Dashboard load error:", err);
  }
}

/* === Redeem Button === */
const redeemBtn = document.getElementById("redeemBtn");
if (redeemBtn) {
  redeemBtn.addEventListener("click", async () => {
    const customerId = localStorage.getItem("customerId");
    if (!customerId) return alert("Not logged in.");

    try {
      const res = await postJson(`${BASE_URL}/api/customers/redeem`, {
        customerId
      });
      alert(res.message || "Redemption processed!");
      loadDashboardData(); // refresh points
    } catch (err) {
      console.error("Redeem error:", err);
      alert("Error redeeming cash.");
    }
  });
}

/* === Auto-load data when dashboard is open === */
document.addEventListener("DOMContentLoaded", loadDashboardData);
