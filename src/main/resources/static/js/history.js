
const historyCustomerId = sessionStorage.getItem("customerId");

function historyMessage(message, isError = false) {
    const element = document.getElementById("message");

    if (element) {
        element.textContent = message;
        element.style.color = isError ? "#dc2626" : "#008f80";
    }
}

async function loadHistoryAccounts() {
    if (!historyCustomerId) {
        window.location.href = "login.html";
        return;
    }

    try {
        const response = await fetch(
            `/api/accounts/customer/${historyCustomerId}`
        );

        if (!response.ok) {
            throw new Error("Unable to load accounts");
        }

        const accounts = await response.json();
        const select = document.getElementById("accountNumber");

        accounts.forEach(account => {
            const option = document.createElement("option");
            option.value = account.accountId;
            option.textContent =
                `${account.accountNumber} (${account.accountType})`;
            select.appendChild(option);
        });

        const params = new URLSearchParams(window.location.search);
        const requestedAccountId = params.get("accountId");

        if (requestedAccountId) {
            const ownedAccount = accounts.find(
                account => String(account.accountId) === requestedAccountId
            );

            if (ownedAccount) {
                select.value = requestedAccountId;
                await loadHistory();
            }
        }

    } catch (error) {
        historyMessage(error.message, true);
    }
}

async function loadHistory() {
    const accountId = document.getElementById("accountNumber").value;
    const table = document.getElementById("historyTable");

    if (!accountId) {
        historyMessage("Please select an account.", true);
        return;
    }

    try {
        const response = await fetch(
            `/api/transactions/history/${accountId}`
        );

        if (!response.ok) {
            throw new Error("Could not load transaction history");
        }

        const transactions = await response.json();

        table.innerHTML = "";

        if (transactions.length === 0) {
            table.innerHTML =
                '<tr><td colspan="6">No transactions found.</td></tr>';
            return;
        }

        transactions.forEach(transaction => {
            const row = document.createElement("tr");

            const values = [
                transaction.transactionReference,
                transaction.transactionType,
                Number(transaction.amount).toLocaleString("en-IN", {
                    style: "currency",
                    currency: "INR"
                }),
                transaction.description,
                transaction.transactionStatus,
                transaction.transactionDate
                    ? new Date(transaction.transactionDate).toLocaleString()
                    : ""
            ];

            values.forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value ?? "";
                row.appendChild(cell);
            });

            table.appendChild(row);
        });

        historyMessage("Transaction history loaded successfully.");

    } catch (error) {
        historyMessage(error.message, true);
    }
}

if (document.getElementById("historyTable")) {
    loadHistoryAccounts();
}
