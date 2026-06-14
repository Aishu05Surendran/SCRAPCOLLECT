// dashboard.js — generic dashboard helpers (customer or collector)

const BASE_URL = "http://localhost:8080";

async function getJson(url) {
  const res = await fetch(url);
  if (!res.ok) throw new Error("Request failed: " + res.status);
  return res.json();
}

/* Customer dashboard: show last 5 orders */
const customerDashboardArea = document.getElementById("customerDashboard");
if (customerDashboardArea) {
  (async function () {
    const customerId = localStorage.getItem("customerId");
    if (!customerId) {
      customerDashboardArea.innerHTML = "<p>Please log in.</p>";
      return;
    }
    try {
      const data = await getJson(`${BASE_URL}/api/scrap/customer/${encodeURIComponent(customerId)}`);
      const items = Array.isArray(data) ? data : (data.items || []);
      const last = items.slice(0, 5);
      customerDashboardArea.innerHTML = last.length ? last.map(s => `<div>${s.id || s.scrapId}: ${s.type} - ${s.status || ""}</div>`).join("") : "<p>No orders yet.</p>";
    } catch (err) {
      console.error("Customer dashboard load error:", err);
      customerDashboardArea.innerHTML = "<p>Error loading dashboard. See console.</p>";
    }
  })();
}

/* Collector dashboard: show assigned + pending counts */
const collectorDashboardArea = document.getElementById("collectorDashboard");
if (collectorDashboardArea) {
  (async function () {
    const collectorId = localStorage.getItem("collectorId");
    if (!collectorId) {
      collectorDashboardArea.innerHTML = "<p>Please log in.</p>";
      return;
    }
    try {
      const items = await getJson(`${BASE_URL}/api/scrap/collector/${encodeURIComponent(collectorId)}`);
      const assigned = (items || []).filter(i => (i.status || "").toLowerCase() === "assigned" || (i.assignedTo && i.assignedTo === collectorId)).length;
      const pending = (items || []).filter(i => (i.status || "").toLowerCase() === "pending").length;
      collectorDashboardArea.innerHTML = `<div>Assigned: ${assigned}</div><div>Pending: ${pending}</div>`;
    } catch (err) {
      console.error("Collector dashboard load error:", err);
      collectorDashboardArea.innerHTML = "<p>Error loading dashboard. See console.</p>";
    }
  })();
}
