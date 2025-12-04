// src/main/resources/public/script.js
let sessionId = null;

document.getElementById("loginBtn").addEventListener("click", async () => {
    const cardNumber = document.getElementById("cardNumber").value.trim();
    const pin = document.getElementById("pin").value.trim();
    const msg = document.getElementById("loginMessage");
    msg.textContent = "";

    if (!cardNumber || !pin) {
        msg.textContent = "Please enter card number and PIN.";
        return;
    }

    const res = await fetch("/api/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ cardNumber, pin })
    });

    const data = await res.json();
    msg.textContent = data.message;

    if (data.success) {
        sessionId = data.sessionId;
        document.getElementById("login-section").classList.add("hidden");
        document.getElementById("dashboard").classList.remove("hidden");
        document.getElementById("welcome").textContent =
            "Welcome, " + (data.holderName || "Customer");
    }
});

async function checkBalance() {
    const res = await fetch("/api/balance?sessionId=" + encodeURIComponent(sessionId));
    const data = await res.json();
    const result = document.getElementById("result");
    if (data.success) {
        result.textContent = "Your balance is ₹" + data.balance;
    } else {
        result.textContent = data.message;
    }
}

async function withdraw() {
    const amountStr = prompt("Enter amount to withdraw:");
    if (!amountStr) return;
    const amount = parseFloat(amountStr);
    if (isNaN(amount) || amount <= 0) {
        alert("Invalid amount.");
        return;
    }

    const res = await fetch("/api/withdraw", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionId, amount })
    });

    const data = await res.json();
    document.getElementById("result").textContent = data.message;
}

async function fastCash() {
    const res = await fetch("/api/fastcash", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionId })
    });
    const data = await res.json();
    document.getElementById("result").textContent = data.message;
}

function showPinChange() {
    document.getElementById("pinChangeSection").classList.toggle("hidden");
}

async function changePin() {
    const oldPin = document.getElementById("oldPin").value.trim();
    const newPin = document.getElementById("newPin").value.trim();
    const confirmPin = document.getElementById("confirmPin").value.trim();
    const result = document.getElementById("result");

    if (!oldPin || !newPin || !confirmPin) {
        result.textContent = "Please fill all PIN fields.";
        return;
    }
    if (newPin !== confirmPin) {
        result.textContent = "New PIN and confirm PIN do not match.";
        return;
    }

    const res = await fetch("/api/changepin", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionId, oldPin, newPin })
    });

    const data = await res.json();
    result.textContent = data.message;
}

async function miniStatement() {
    const res = await fetch("/api/ministatement?sessionId=" +
        encodeURIComponent(sessionId));
    const data = await res.json();
    const statementDiv = document.getElementById("statement");

    if (!data.success) {
        statementDiv.textContent = data.message;
        return;
    }

    if (!data.transactions || data.transactions.length === 0) {
        statementDiv.textContent = "No transactions yet.";
        return;
    }

    let html = "<h3>Mini Statement (Last 5)</h3><ul>";
    data.transactions.forEach(t => {
    const date = new Date(t.dateTime);
    const formatted = date.toLocaleString();
    html += `<li>${formatted} | ${t.type} | ₹${t.amount} | ${t.remarks}</li>`;
});

    html += "</ul>";
    statementDiv.innerHTML = html;
}

function logout() {
    sessionId = null;
    document.getElementById("dashboard").classList.add("hidden");
    document.getElementById("login-section").classList.remove("hidden");
    document.getElementById("result").textContent = "";
    document.getElementById("statement").textContent = "";
}
