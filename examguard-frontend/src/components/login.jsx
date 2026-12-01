
import { useState } from "react";

const BACKEND_URL = "http://localhost:8080";

function Login({ onMfaRequired }) {
    const [mode, setMode] = useState("login");
    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    const handleLogin = async (e) => {
        e.preventDefault();

        const cleanEmail = email.trim().toLowerCase();

        if (!cleanEmail || !password) {
            setMessage("Please enter email and password.");
            return;
        }

        setLoading(true);
        setMessage("");

        try {
            const response = await fetch(`${BACKEND_URL}/api/auth/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({
                    email: cleanEmail,
                    password,
                }),
            });

            const data = await response.text();

            if (!response.ok) {
                throw new Error(data || `Login failed (${response.status}).`);
            }

            setMessage("MFA code generated. Check the backend console.");

            if (typeof onMfaRequired === "function") {
                onMfaRequired(cleanEmail);
            } else {
                setMessage("MFA screen callback is missing.");
            }
        } catch (error) {
            console.error("Login error:", error);
            setMessage(error.message || "Unable to connect to backend.");
        } finally {
            setLoading(false);
        }
    };

    const handleRegister = async (e) => {
        e.preventDefault();

        const cleanEmail = email.trim().toLowerCase();

        if (!name.trim() || !cleanEmail || !password) {
            setMessage("Please fill in all fields.");
            return;
        }

        if (password.length < 8) {
            setMessage("Password must contain at least 8 characters.");
            return;
        }

        setLoading(true);
        setMessage("");

        try {
            const response = await fetch(`${BACKEND_URL}/api/auth/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({
                    name: name.trim(),
                    email: cleanEmail,
                    password,
                }),
            });

            const data = await response.text();

            if (!response.ok) {
                throw new Error(data || `Registration failed (${response.status}).`);
            }

            setMessage("Student account created successfully. Please log in.");
            setMode("login");
            setName("");
            setPassword("");
        } catch (error) {
            console.error("Registration error:", error);
            setMessage(error.message || "Unable to register.");
        } finally {
            setLoading(false);
        }
    };

    const inputStyle = {
        width: "100%",
        padding: "12px",
        border: "1px solid #d1d5db",
        borderRadius: "8px",
        boxSizing: "border-box",
        fontSize: "14px",
    };

    const labelStyle = {
        display: "block",
        marginBottom: "8px",
        fontWeight: "bold",
        color: "#374151",
    };

    const isRegister = mode === "register";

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
                    maxWidth: "420px",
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

                <p style={{ color: "#6b7280", marginBottom: "25px" }}>
                    Secure Examination Paper Management System
                </p>

                <h2 style={{ color: "#111827", fontSize: "21px" }}>
                    {isRegister ? "Create Student Account" : "Welcome Back"}
                </h2>

                <p style={{ color: "#6b7280", fontSize: "13px" }}>
                    {isRegister
                        ? "Register as a student to participate in online exams."
                        : "Sign in to access your secure examination dashboard."}
                </p>

                <form onSubmit={isRegister ? handleRegister : handleLogin}>
                    {isRegister && (
                        <div style={{ marginBottom: "18px" }}>
                            <label htmlFor="name" style={labelStyle}>
                                Full Name
                            </label>
                            <input
                                id="name"
                                type="text"
                                required
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                placeholder="Enter your full name"
                                style={inputStyle}
                            />
                        </div>
                    )}

                    <div style={{ marginBottom: "18px" }}>
                        <label htmlFor="email" style={labelStyle}>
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
                            style={inputStyle}
                        />
                    </div>

                    <div style={{ marginBottom: "20px" }}>
                        <label htmlFor="password" style={labelStyle}>
                            Password
                        </label>
                        <input
                            id="password"
                            type="password"
                            autoComplete={
                                isRegister ? "new-password" : "current-password"
                            }
                            minLength={isRegister ? 8 : undefined}
                            required
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            placeholder={
                                isRegister
                                    ? "Minimum 8 characters"
                                    : "Enter password"
                            }
                            style={inputStyle}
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
                        {loading
                            ? "Please wait..."
                            : isRegister
                                ? "Create Student Account"
                                : "Login"}
                    </button>
                </form>

                <div style={{ textAlign: "center", marginTop: "22px" }}>
                    <span style={{ color: "#6b7280", fontSize: "14px" }}>
                        {isRegister
                            ? "Already have an account? "
                            : "New student? "}
                    </span>

                    <button
                        type="button"
                        disabled={loading}
                        onClick={() => {
                            setMode(isRegister ? "login" : "register");
                            setMessage("");
                        }}
                        style={{
                            background: "none",
                            border: "none",
                            color: "#2563eb",
                            cursor: "pointer",
                            fontWeight: "bold",
                            fontSize: "14px",
                        }}
                    >
                        {isRegister ? "Login" : "Create Account"}
                    </button>
                </div>

                {message && (
                    <p
                        role="status"
                        style={{
                            marginTop: "20px",
                            overflowWrap: "anywhere",
                            color: message.includes("successfully")
                            || message.startsWith("MFA code generated")
                                ? "#15803d"
                                : "#dc2626",
                            fontSize: "14px",
                        }}
                    >
                        {message}
                    </p>
                )}

                <p
                    style={{
                        marginTop: "22px",
                        textAlign: "center",
                        color: "#9ca3af",
                        fontSize: "12px",
                    }}
                >
                    Public registration is restricted to STUDENT accounts.
                </p>
            </div>
        </div>
    );
}

export default Login;
