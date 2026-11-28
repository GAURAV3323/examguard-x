import { useState } from "react";

const BACKEND_URL = "http://localhost:8080";

function MfaVerify({ email, onLoginSuccess }) {
    const [code, setCode] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    const verifyMfa = async (e) => {
        e.preventDefault();

        if (!code.trim()) {
            setMessage("Please enter the MFA code.");
            return;
        }

        setLoading(true);
        setMessage("");

        try {
            const response = await fetch(
                `${BACKEND_URL}/api/auth/verify-mfa`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        email: email,
                        code: code.trim(),
                    }),
                }
            );

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.message || "MFA verification failed."
                );
            }

            if (!data.token) {
                throw new Error(
                    "MFA verification succeeded, but no JWT token was returned."
                );
            }

            // Save JWT token
            localStorage.setItem(
                "examguard_token",
                data.token
            );

            // Save user information
            localStorage.setItem(
                "examguard_user",
                JSON.stringify({
                    userId: data.userId,
                    name: data.name,
                    email: data.email,
                    role: data.role,
                })
            );

            setMessage("MFA verified successfully.");

            // Navigate to dashboard
            onLoginSuccess(data);
        } catch (error) {
            console.error("MFA verification error:", error);

            setMessage(
                error.message || "MFA verification failed."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div
            style={{
                minHeight: "100vh",
                display: "flex",
                justifyContent: "center",
                alignItems: "center",
                background: "#f4f7fb",
                fontFamily: "Arial, sans-serif",
            }}
        >
            <div
                style={{
                    width: "400px",
                    maxWidth: "90%",
                    background: "white",
                    padding: "35px",
                    borderRadius: "15px",
                    boxShadow: "0 5px 20px rgba(0,0,0,0.1)",
                }}
            >
                <h1
                    style={{
                        marginBottom: "10px",
                        color: "#111827",
                    }}
                >
                    ExamGuard-X
                </h1>

                <p
                    style={{
                        color: "#6b7280",
                        marginBottom: "25px",
                    }}
                >
                    Multi-Factor Authentication
                </p>

                <p>MFA code sent for:</p>
                <strong>{email}</strong>

                <form onSubmit={verifyMfa}>
                    <div style={{ marginTop: "20px" }}>
                        <label htmlFor="mfa-code">
                            MFA Code
                        </label>

                        <input
                            id="mfa-code"
                            type="text"
                            inputMode="numeric"
                            autoComplete="one-time-code"
                            value={code}
                            onChange={(e) =>
                                setCode(
                                    e.target.value
                                        .replace(/\D/g, "")
                                        .slice(0, 6)
                                )
                            }
                            placeholder="Enter 6-digit MFA code"
                            maxLength={6}
                            required
                            style={{
                                width: "100%",
                                padding: "12px",
                                marginTop: "8px",
                                border: "1px solid #d1d5db",
                                borderRadius: "8px",
                                boxSizing: "border-box",
                            }}
                        />
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        style={{
                            width: "100%",
                            marginTop: "20px",
                            padding: "12px",
                            background: "#111827",
                            color: "white",
                            border: "none",
                            borderRadius: "8px",
                            cursor: loading ? "not-allowed" : "pointer",
                        }}
                    >
                        {loading ? "Verifying..." : "Verify MFA"}
                    </button>
                </form>

                {message && (
                    <p
                        style={{
                            marginTop: "20px",
                            color: message.includes("successfully")
                                ? "green"
                                : "#dc2626",
                        }}
                    >
                        {message}
                    </p>
                )}
            </div>
        </div>
    );
}

export default MfaVerify;