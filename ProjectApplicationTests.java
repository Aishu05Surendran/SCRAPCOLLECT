// leaderboard.js — fetch leaderboard if backend exposes it

const BASE_URL = "http://localhost:8080";

const leaderboardContainer = document.getElementById("leaderboardContainer");
if (leaderboardContainer) {
  (async function () {
    try {
      const res = await fetch(`${BASE_URL}/api/customers/leaderboard`);
      if (!res.ok) {
        // endpoint might not exist — show fallback
        leaderboardContainer.innerHTML = "<p>No leaderboard available from server.</p>";
        return;
      }
      const data = await res.json();
      const rows = (Array.isArray(data) ? data : (data.items || [])).map((u, i) =>
        `<div class="leader">${i+1}. ${u.name || u.customerName || u.email || "Unknown"} — ${u.points || u.score || 0} pts</div>`
      ).join("");
      leaderboardContainer.innerHTML = rows || "<p>No leaderboard entries.</p>";
    } catch (err) {
      console.error("Leaderboard load error:", err);
      leaderboardContainer.innerHTML = "<p>Error loading leaderboard. See console.</p>";
    }
  })();
}
