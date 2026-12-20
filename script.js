
const API_URL = "https://transactlive.onrender.com/api";

// REGISTER
const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const user = {
            fullName: document.getElementById("fullName").value,
            email: document.getElementById("registerEmail").value,
            password: document.getElementById("registerPassword").value,
            phoneNumber: document.getElementById("phoneNumber").value
        };

        try {
            const response = await fetch(`${API_URL}/users/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(user)
            });

            const result = await response.json();

            if (response.ok) {
                alert("Registration successful! Please login.");
                window.location.href = "login.html";
            } else {
                alert("Registration failed: " + JSON.stringify(result));
            }

        } catch (error) {
            alert("Cannot connect to backend. Make sure Spring Boot is running.");
        }
    });
}

// LOGIN
const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const loginData = {
            email: document.getElementById("email").value,
            password: document.getElementById("password").value
        };

        try {
            const response = await fetch(`${API_URL}/users/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(loginData)
            });

            const result = await response.json();

            if (response.ok) {
                alert("Login successful!");
              sessionStorage.setItem("transactliveUser", JSON.stringify(result));
               window.location.href = "dashboard.html";
            } else {
                alert("Login failed: " + JSON.stringify(result));
            }

        } catch (error) {
            alert("Cannot connect to backend. Make sure Spring Boot is running.");
        }
    });
}

function logout() {
    sessionStorage.removeItem("transactliveUser");
    alert("You have logged out successfully!");
    window.location.href = "login.html";
}

async function checkBalance() {
    const accountNumber = document.getElementById("accountNumber").value;

    if (!accountNumber) {
        alert("Please enter your account number");
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/accounts/${accountNumber}`
        );

        if (!response.ok) {
            alert("Account not found");
            return;
        }

        const account = await response.json();

        document.getElementById("balanceResult").innerText =
            "Available Balance: ₹" + account.balance;

    } catch (error) {
        alert("Unable to connect to the banking server");
    }
}

const transferForm = document.getElementById("transferForm");

if (transferForm) {
    transferForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const sender = document.getElementById("senderAccount").value;
        const receiver = document.getElementById("receiverAccount").value;
        const amount = document.getElementById("transferAmount").value;

        try {
            const response = await fetch(
                `${API_URL}/transactions/transfer?senderAccount=${encodeURIComponent(sender)}&receiverAccount=${encodeURIComponent(receiver)}&amount=${encodeURIComponent(amount)}`,
                {
                    method: "POST"
                }
            );

            const result = await response.json();

            if (response.ok) {
                document.getElementById("transferResult").innerText =
                    "Transfer successful! Transaction ID: " + result.id;
                transferForm.reset();
            } else {
                document.getElementById("transferResult").innerText =
                    "Transfer failed: " + JSON.stringify(result);
            }

        } catch (error) {
            alert("Cannot connect to banking server.");
        }
    });
}

const upiForm = document.getElementById("upiForm");

if (upiForm) {
    upiForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const sender = document.getElementById("upiSender").value;
        const receiver = document.getElementById("receiverUpi").value;
        const amount = document.getElementById("upiAmount").value;

        try {
            const response = await fetch(
                `${API_URL}/upi/pay?senderAccountNumber=${encodeURIComponent(sender)}&receiverUpiId=${encodeURIComponent(receiver)}&amount=${encodeURIComponent(amount)}`,
                {
                    method: "POST"
                }
            );

            const result = await response.json();

            if (response.ok) {
                document.getElementById("upiResult").innerText =
                    "Payment successful! Transaction ID: " + result.id;

                upiForm.reset();
            } else {
                document.getElementById("upiResult").innerText =
                    "Payment failed: " + JSON.stringify(result);
            }

        } catch (error) {
            alert("Cannot connect to banking server.");
        }
    });
}

async function loadHistory() {
    const accountNumber =
        document.getElementById("historyAccount").value;

    if (!accountNumber) {
        alert("Please enter your account number");
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/transactions/history/${encodeURIComponent(accountNumber)}`
        );

        if (!response.ok) {
            alert("Unable to load transaction history");
            return;
        }

        const transactions = await response.json();

        const result = document.getElementById("historyResult");

        if (transactions.length === 0) {
            result.innerHTML = "<p>No transactions found.</p>";
            return;
        }

        result.innerHTML = transactions.map(transaction => `
            <div class="dashboard-card" style="margin:15px 0">
                <h3>Transaction #${transaction.id}</h3>
                <p>Type: ${transaction.transactionType}</p>
                <p>Amount: ₹${transaction.amount}</p>
                <p>Status: ${transaction.status}</p>
                <p>Reference: ${transaction.referenceNumber}</p>
                <button onclick="viewReceipt(${transaction.id})">
                    View Receipt
                </button>
            </div>
        `).join("");

    } catch (error) {
        alert("Cannot connect to banking server.");
    }
}

function viewReceipt(transactionId) {
    window.location.href = `receipt.html?id=${transactionId}`;
}

async function loadReceipt() {
    const params = new URLSearchParams(window.location.search);
    const transactionId = params.get("id");

    const receiptDetails = document.getElementById("receiptDetails");

    if (!transactionId) {
        receiptDetails.innerHTML = "<p>Transaction ID is missing.</p>";
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/receipts/${encodeURIComponent(transactionId)}`
        );

        if (!response.ok) {
            receiptDetails.innerHTML = "<p>Receipt not found.</p>";
            return;
        }

        const receipt = await response.json();

        receiptDetails.innerHTML = `
            <h2>TransactLive Receipt</h2>
            <p>Transaction ID: ${receipt.transactionId}</p>
            <p>Reference Number: ${receipt.referenceNumber}</p>
            <p>Transaction Type: ${receipt.transactionType}</p>
            <p>Sender Account: ${receipt.senderAccount}</p>
            <p>Receiver Account: ${receipt.receiverAccount}</p>
            <p>Amount: ₹${receipt.amount}</p>
            <p>Date: ${receipt.date}</p>
            <p>Status: ${receipt.status}</p>
        `;

    } catch (error) {
        receiptDetails.innerHTML =
            "<p>Cannot connect to banking server.</p>";
    }
}

if (document.getElementById("receiptDetails")) {
    loadReceipt();
}

const beneficiaryForm = document.getElementById("beneficiaryForm");

if (beneficiaryForm) {
    beneficiaryForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const userId = document.getElementById("beneficiaryUserId").value;

        const beneficiary = {
            beneficiaryName: document.getElementById("beneficiaryName").value,
            accountNumber: document.getElementById("beneficiaryAccount").value
        };

        try {
            const response = await fetch(
                `${API_URL}/beneficiaries/add/${userId}`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(beneficiary)
                }
            );

            const result = await response.json();

            if (response.ok) {
                alert("Beneficiary added successfully!");
                beneficiaryForm.reset();
            } else {
                alert("Failed to add beneficiary: " + JSON.stringify(result));
            }

        } catch (error) {
            alert("Cannot connect to banking server.");
        }
    });
}

async function loadBeneficiaries() {
    const userId = document.getElementById("beneficiaryUserId").value;
    const resultDiv = document.getElementById("beneficiaryResult");

    if (!userId) {
        alert("Please enter your User ID");
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/beneficiaries/user/${userId}`
        );

        if (!response.ok) {
            resultDiv.innerHTML = "<p>Unable to load beneficiaries.</p>";
            return;
        }

        const beneficiaries = await response.json();

        if (beneficiaries.length === 0) {
            resultDiv.innerHTML = "<p>No beneficiaries found.</p>";
            return;
        }

        resultDiv.innerHTML = beneficiaries.map(item => `
            <div class="dashboard-card">
                <h3>${item.beneficiaryName}</h3>
                <p>Account Number: ${item.accountNumber}</p>
            </div>
        `).join("");

    } catch (error) {
        alert("Cannot connect to banking server.");
    }
}

const qrForm = document.getElementById("qrForm");

if (qrForm) {
    qrForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const upiId = document.getElementById("qrUpiId").value;
        const amount = document.getElementById("qrAmount").value;

        const qrResult = document.getElementById("qrResult");

        try {
            const response = await fetch(
                `${API_URL}/qr/generate?upiId=${encodeURIComponent(upiId)}&amount=${encodeURIComponent(amount)}`
            );

            if (!response.ok) {
                qrResult.innerHTML = "<p>QR generation failed.</p>";
                return;
            }

            const result = await response.json();

            qrResult.innerHTML = `
                <h3>Your Payment QR Code</h3>
                <img
                 src="${result.qrCode}"
                    alt="Payment QR Code"
                    style="width:250px; height:250px;">
                <p>UPI ID: ${upiId}</p>
                <p>Amount: ₹${amount}</p>
            `;

        } catch (error) {
            qrResult.innerHTML =
                "<p>Cannot connect to banking server.</p>";
        }
    });
}


const otpGenerateForm = document.getElementById("otpGenerateForm");

if (otpGenerateForm) {
    otpGenerateForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const email = document.getElementById("otpEmail").value;

        try {
            const response = await fetch(
                `${API_URL}/otp/generate?email=${encodeURIComponent(email)}`,
                {
                    method: "POST"
                }
            );

            const result = await response.json();

            if (response.ok) {
                document.getElementById("otpGenerateResult").innerHTML = `
                    <h3>${result.message}</h3>
                    <p>Your OTP is: <strong>${result.otp}</strong></p>
                `;
            } else {
                document.getElementById("otpGenerateResult").innerText =
                    "OTP generation failed: " + JSON.stringify(result);
            }

        } catch (error) {
            alert("Cannot connect to banking server.");
        }
    });
}

const otpVerifyForm = document.getElementById("otpVerifyForm");

if (otpVerifyForm) {
    otpVerifyForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const email = document.getElementById("otpEmail").value;
        const otp = document.getElementById("otpCode").value;

        try {
            const response = await fetch(
                `${API_URL}/otp/verify?email=${encodeURIComponent(email)}&otp=${encodeURIComponent(otp)}`,
                {
                    method: "POST"
                }
            );

            const result = await response.text();

            document.getElementById("otpVerifyResult").innerText =
                response.ok
                    ? "OTP verification successful!"
                    : "OTP verification failed: " + result;

        } catch (error) {
            alert("Cannot connect to banking server.");
        }
    });
}
