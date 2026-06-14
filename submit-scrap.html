// login.js

const loginForm = document.getElementById("loginForm");

loginForm.addEventListener("submit", async (e) => {
    e.preventDefault(); // prevent page reload

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    try {
        const res = await fetch("http://localhost:8080/api/collectors/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });

        if (!res.ok) throw new Error("Login failed");

        const data = await res.json();

        if (data.success) {
            // Save collector ID in localStorage
            localStorage.setItem("collectorId", data.collectorId);

            // Redirect to collector dashboard
            window.location.href = "collector/dashboard.html";
        } else {
            alert("Invalid email or password");
        }

    } catch (err) {
        console.error(err);
        alert("Error during login. Check console.");
    }
});
