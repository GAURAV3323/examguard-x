
import { useState } from "react";

const BACKEND_URL = "http://localhost:8080";

function Login({ onMfaRequired }) {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    const handleLogin = async (e) => {
        e.preventDefault();

        const cleanEmail = email.trim();

        if (!cleanEmail || !password) {
            setMessage("Please enter email and password.");
            return;
        }

        setLoading(true);
        setMessage("");

        try {
            const response = await fetch(
                `${BACKEND_URL}/api/auth/login`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        email: cleanEmail,
                        password,
                    }),
                }
            );

            const data = await response.text();

            if (!response.ok) {
                throw new Error(
                    data || `Login failed (${response.status}).`
                );
            }

            // The backend should return success only when
            // it has generated an MFA challenge.
            setMessage("MFA code generated. Check the backend console.");

            if (typeof onMfaRequired === "function") {
                onMfaRequired(cleanEmail);
            } else {
                setMessage(
                    "Login succeeded, but the MFA screen callback is missing."
                );
            }
        } catch (error) {
            console.error("Login error:", error);
            setMessage(
                error.message || "Unable to connect to the backend."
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
                padding: "20px",
                boxSizing: "border-box",
            }}
        >
            <div
                style={{
                    width: "100%",
                    maxWidth: "400px",
                    background: "white",
                    padding: "35px",
                    borderRadius: "15px",
                    boxShadow: "0 5px 20px rgba(0,0,0,0.1)",
                    boxSizing: "border-box",
                }}
            >
                <h1 style={{ marginBottom: "8px", color: "#111827" }}>
                    ExamGuard-X
                </h1>

                <p style={{ color: "#6b7280", marginBottom: "30px" }}>
                    Secure Examination Paper Management System
                </p>

                <form onSubmit={handleLogin}>
                    <div style={{ marginBottom: "20px" }}>
                        <label
                            htmlFor="email"
                            style={{
                                display: "block",
                                marginBottom: "8px",
                                fontWeight: "bold",
                            }}
                        >
                            Email
                        </label>

                        <input
                            id="email"
                            type="email"
                            autoComplete="username"
                            required
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="Enter email"
                            style={{
                                width: "100%",
                                padding: "12px",
                                border: "1px solid #d1d5db",
                                borderRadius: "8px",
                                boxSizing: "border-box",
                            }}
                        />
                    </div>

                    <div style={{ marginBottom: "20px" }}>
                        <label
                            htmlFor="password"
                            style={{
                                display: "block",
                                marginBottom: "8px",
                                fontWeight: "bold",
                            }}
                        >
                            Password
                        </label>

                        <input
                            id="password"
                            type="password"
                            autoComplete="current-password"
                            required
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            placeholder="Enter password"
                            style={{
                                width: "100%",
                                padding: "12px",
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
                            padding: "13px",
                            background: loading ? "#6b7280" : "#111827",
                            color: "white",
                            border: "none",
                            borderRadius: "8px",
                            cursor: loading ? "not-allowed" : "pointer",
                            fontSize: "16px",
                        }}
                    >
                        {loading ? "Logging in..." : "Login"}
                    </button>
                </form>

                {message && (
                    <p
                        role="status"
                        style={{
                            marginTop: "20px",
                            overflowWrap: "anywhere",
                            color: message.startsWith("MFA code generated")
                                ? "#15803d"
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

export default Login;
