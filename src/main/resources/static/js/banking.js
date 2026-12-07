
document.addEventListener("DOMContentLoaded", function () {

    const bankingForm = document.getElementById("bankingForm");
    const transferForm = document.getElementById("transferForm");

    // Load customer accounts
    async function loadAccounts(selectId) {
        const customerId = sessionStorage.getItem("customerId");

        if (!customerId) {
            window.location.href = "login.html";
            return;
        }

        const select = document.getElementById(selectId);

        if (!select) return;

        try {
            const response = await fetch(
                `/api/accounts/customer/${customerId}`
            );

            if (!response.ok) {
                throw new Error("Unable to load accounts");
            }

            const accounts = await response.json();

            select.innerHTML = '<option value="">Select Account</option>';

            accounts.forEach(function (account) {
                const option = document.createElement("option");

                option.value = account.accountNumber;
                option.textContent =
                    account.accountNumber + " - " +
                    account.accountType + " (₹" +
                    account.balance + ")";

                select.appendChild(option);
            });

        } catch (error) {
            console.error("Account loading error:", error);
        }
    }

    // Deposit and Withdrawal
    if (bankingForm) {

        const operation = bankingForm.dataset.operation;

        const accountSelect = document.getElementById("accountNumber");

        if (accountSelect) {
            loadAccounts("accountNumber");
        }

        bankingForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const accountNumber = accountSelect.value;
            const amount = Number(
                document.getElementById("amount").value
            );

            const message = document.getElementById("message");

            if (!accountNumber || amount <= 0 || !Number.isFinite(amount)) {
                message.textContent = "Please enter valid details.";
                return;
            }

            const endpoint =
                operation === "deposit"
                    ? "/api/transactions/deposit"
                    : "/api/transactions/withdraw";

            try {
                const response = await fetch(endpoint, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        accountNumber: accountNumber,
                        amount: amount
                    })
                });

                const result = await response.json();

                if (!response.ok) {
                    throw new Error(
                        result.message || result.error ||
                        "Transaction failed"
                    );
                }

                message.textContent =
                    result.message || "Transaction successful!";

                bankingForm.reset();

                loadAccounts("accountNumber");

            } catch (error) {
                message.textContent = error.message;
            }
        });
    }

    // Transfer
    if (transferForm) {

        loadAccounts("fromAccountNumber");

        transferForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const fromAccountNumber =
                document.getElementById("fromAccountNumber").value;

            const toAccountNumber =
                document.getElementById("toAccountNumber").value;

            const amount = Number(
                document.getElementById("amount").value
            );

            const message = document.getElementById("message");

            if (
                !fromAccountNumber ||
                !toAccountNumber ||
                amount <= 0 ||
                !Number.isFinite(amount)
            ) {
                message.textContent = "Please enter valid transfer details.";
                return;
            }

            if (fromAccountNumber === toAccountNumber) {
                message.textContent =
                    "Source and destination accounts must be different.";
                return;
            }

            try {
                const response = await fetch(
                    "/api/transactions/transfer",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            fromAccountNumber: fromAccountNumber,
                            toAccountNumber: toAccountNumber,
                            amount: amount
                        })
                    }
                );

                const result = await response.text();

                if (!response.ok) {
                    throw new Error(result || "Transfer failed");
                }

                message.textContent = result || "Transfer successful!";

                transferForm.reset();

                loadAccounts("fromAccountNumber");

            } catch (error) {
                message.textContent = error.message;
            }
        });
    }

});
