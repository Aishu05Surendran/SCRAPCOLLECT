document.addEventListener("DOMContentLoaded", () => {
  const collectorId = localStorage.getItem("collectorId");

  if (!collectorId) {
    window.location.href = "/collector-login";
    return;
  }

  // Fetch collector info
  fetch(`/api/collectors/${collectorId}`)
    .then(res => res.json())
    .then(data => {
      document.getElementById("collectorName").textContent = data.name || "Collector";
    })
    .catch(() => console.error("Failed to load collector info"));

  document.getElementById("viewPickupsBtn").addEventListener("click", () => {
    document.getElementById("instructionsSection").classList.add("hidden");
    document.getElementById("assignedSection").classList.remove("hidden");
    loadAssignedPickups(collectorId);
  });
});

function loadAssignedPickups(collectorId) {
  // In a real app, this would call an endpoint like /api/pickups/collector/{id}
  const pickupList = document.getElementById("pickupList");
  pickupList.innerHTML = `
    <p>Loading your assigned pickups...</p>
  `;

  setTimeout(() => {
    pickupList.innerHTML = `
      <div class="pickup-card">
        <h4>Scrap from: John Doe</h4>
        <p>Material: Plastic</p>
        <p>Weight: 5kg</p>
        <p>Address: 123 Green Street, Cityville</p>
        <button class="btn-primary" onclick="markCompleted()">Mark Completed</button>
      </div>
    `;
  }, 1000);
}

function markCompleted() {
  alert("Pickup marked as completed! 🎉");
}

function logout() {
  localStorage.removeItem("collectorId");
  window.location.href = "/collector-login";
}
