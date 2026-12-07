
const API_BASE = "/api";

const registerForm = document.getElementById("registerForm");
const loginForm = document.getElementById("loginForm");

function showMessage(message, isError = false) {
    const messageElement = document.getElementById("message");

    if (messageElement) {
        messageElement.textContent = message;
        messageElement.style.color = isError ? "#dc2626" : "#008f80";
    }
}

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const customer = {
            fullName: document.getElementById("fullName").value.trim(),
            email: document.getElementById("email").value.trim(),
            phone: document.getElementById("phone").value.trim(),
            address: document.getElementById("address").value.trim(),
            password: document.getElementById("password").value
        };

        try {
            const response = await fetch(`${API_BASE}/auth/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(customer)
            });

            const result = await response.text();

            if (!response.ok) {
                throw new Error(result || "Registration failed");
            }

            showMessage("Registration successful! Please login.");

            registerForm.reset();

            setTimeout(() => {
                window.location.href = "login.html";
            }, 1200);

        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const loginData = {
            email: document.getElementById("email").value.trim(),
            password: document.getElementById("password").value
        };

        try {
            const response = await fetch(`${API_BASE}/auth/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(loginData)
            });

            const customer = await response.json();

            if (!response.ok) {
                throw new Error(customer.error || "Login failed");
            }

            if (!customer.customerId) {
                throw new Error("Customer information missing");
            }

            sessionStorage.setItem("customerId", customer.customerId);
            sessionStorage.setItem("customerName", customer.fullName);

            window.location.href = "dashboard.html";

        } catch (error) {
            showMessage(error.message, true);
        }
    });
}
