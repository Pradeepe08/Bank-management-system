
const customerId = sessionStorage.getItem("customerId");

function checkLogin() {
    if (!customerId) {
        window.location.href = "login.html";
        return false;
    }
    return true;
}

function logout() {
    sessionStorage.clear();
    window.location.href = "login.html";
}

async function loadDashboard() {
    if (!checkLogin()) return;

    try {
        const response = await fetch(`/api/dashboard/${customerId}`);

        if (!response.ok) {
            throw new Error("Could not load dashboard");
        }

        const data = await response.json();

        document.getElementById("welcomeMessage").textContent =
            `Welcome, ${data.customerName}!`;

        document.getElementById("totalAccounts").textContent =
            data.totalAccounts;

        document.getElementById("totalBalance").textContent =
            Number(data.totalBalance).toLocaleString("en-IN", {
                style: "currency",
                currency: "INR"
            });

        document.getElementById("totalTransactions").textContent =
            data.totalTransactions;

        await loadAccounts();

    } catch (error) {
        document.getElementById("dashboardMessage").textContent =
            error.message;
    }
}

async function loadAccounts() {
    const response = await fetch(`/api/accounts/customer/${customerId}`);

    if (!response.ok) {
        throw new Error("Could not load accounts");
    }

    const accounts = await response.json();
    const table = document.getElementById("accountTable");

    table.innerHTML = "";

    if (accounts.length === 0) {
        table.innerHTML =
            '<tr><td colspan="5">No accounts found. Create an account.</td></tr>';
        return;
    }

    accounts.forEach(account => {
        const row = document.createElement("tr");

        const values = [
            account.accountNumber,
            account.accountType,
            Number(account.balance).toLocaleString("en-IN", {
                style: "currency",
                currency: "INR"
            }),
            account.accountStatus
        ];

        values.forEach(value => {
            const cell = document.createElement("td");
            cell.textContent = value ?? "";
            row.appendChild(cell);
        });

        const actionCell = document.createElement("td");

        // History link
        const link = document.createElement("a");
        link.href = `history.html?accountId=${encodeURIComponent(account.accountId)}`;
        link.textContent = "History";
        actionCell.appendChild(link);

        // Close Account button for active accounts only
        if (account.accountStatus === "ACTIVE") {
            const closeButton = document.createElement("button");

            closeButton.textContent = "Close Account";
            closeButton.className = "btn";
            closeButton.style.marginLeft = "10px";

            closeButton.addEventListener("click", () => {
                closeAccount(account.accountNumber);
            });

            actionCell.appendChild(closeButton);
        } else {
            const closedText = document.createElement("span");
            closedText.textContent = " Closed";
            actionCell.appendChild(closedText);
        }

        row.appendChild(actionCell);
        table.appendChild(row);
    });
}

// Close Account Function
async function closeAccount(accountNumber) {

    if (!checkLogin()) return;

    const confirmed = confirm(
        `Are you sure you want to close account ${accountNumber}?`
    );

    if (!confirmed) return;

    const message = document.getElementById("dashboardMessage");

    try {
        const response = await fetch(
            `/api/accounts/close/${customerId}/${encodeURIComponent(accountNumber)}`,
            {
                method: "PUT"
            }
        );

        const responseText = await response.text();

        if (!response.ok) {
            let errorMessage = responseText;

            try {
                const errorData = JSON.parse(responseText);
                errorMessage = errorData.message || errorData.error || responseText;
            } catch (e) {
                // Keep original response text
            }

            throw new Error(errorMessage || "Account closing failed");
        }

        message.textContent = "Account closed successfully!";

        await loadDashboard();

    } catch (error) {
        message.textContent = error.message;
    }
}

async function createAccount() {
    if (!checkLogin()) return;

    const accountType = document.getElementById("accountType").value;

    try {
        const response = await fetch(
            `/api/accounts/create/${customerId}?accountType=${accountType}`,
            { method: "POST" }
        );

        if (!response.ok) {
            throw new Error("Account creation failed");
        }

        document.getElementById("dashboardMessage").textContent =
            "Account created successfully!";

        await loadDashboard();

    } catch (error) {
        document.getElementById("dashboardMessage").textContent =
            error.message;
    }
}

if (document.getElementById("accountTable")) {
    loadDashboard();
}
