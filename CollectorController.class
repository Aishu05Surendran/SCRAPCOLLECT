// reward.js — fetch customer rewards with safe fallbacks

const BASE_URL = "http://localhost:8080";

const rewardContainer = document.getElementById("rewardContainer");
if (rewardContainer) {
  (async function () {
    const customerId = localStorage.getItem("customerId");
    if (!customerId) {
      rewardContainer.innerHTML = "<p>Please log in to view rewards.</p>";
      return;
    }
    try {
      // try common patterns
      const tryUrls = [
        `${BASE_URL}/api/customers/${encodeURIComponent(customerId)}/rewards`,
        `${BASE_URL}/api/customers/rewards/${encodeURIComponent(customerId)}`,
        `${BASE_URL}/api/customers/${encodeURIComponent(customerId)}`, // maybe wrapped in customer object
      ];
      let data = null;
      for (const url of tryUrls) {
        try {
          const res = await fetch(url);
          if (!res.ok) continue;
          const json = await res.json();
          if (json) { data = json; break; }
        } catch (_) { continue; }
      }
      if (!data) {
        rewardContainer.innerHTML = "<p>Rewards information not available from server.</p>";
        return;
      }
      // normalize
      const points = data.points || data.rewardPoints || (data.customer && data.customer.points) || 0;
      const history = data.history || data.rewards || [];
      rewardContainer.innerHTML = `<div><strong>Points:</strong> ${points}</div>` +
        (history.length ? `<div>${history.map(h => `<div>${h.date || ""} - ${h.description || h.note || ""} - ${h.points || ""}</div>`).join("")}</div>` : "<div>No reward history.</div>");
    } catch (err) {
      console.error("Rewards error:", err);
      rewardContainer.innerHTML = "<p>Error loading rewards. See console.</p>";
    }
  })();
}
