import { useEffect, useState } from "react";
import Login from "./components/login";
import MfaVerify from "./components/MfaVerify";
import CreatePaper from "./components/CreatePaper";

const BACKEND_URL = "http://localhost:8080";

function App() {
    const [screen, setScreen] = useState("login");
    const [email, setEmail] = useState("");

    const [backendStatus, setBackendStatus] =
        useState("Checking...");

    const [papers, setPapers] = useState([]);
    const [threats, setThreats] = useState([]);

    const [securityDashboard, setSecurityDashboard] =
        useState(null);

    const [error, setError] = useState("");
    const [actionMessage, setActionMessage] =
        useState("");

    const [selectedPaper, setSelectedPaper] =
        useState(null);

    const [loadingContent, setLoadingContent] =
        useState(false);

    useEffect(() => {
        checkBackend();
    }, []);

    // ==========================================
    // GET TOKEN
    // ==========================================

    const getToken = () => {
        return localStorage.getItem(
            "examguard_token"
        );
    };

    // ==========================================
    // CHECK BACKEND
    // ==========================================

    const checkBackend = async () => {
        try {
            const response = await fetch(
                BACKEND_URL + "/"
            );

            if (!response.ok) {
                throw new Error(
                    "Backend returned status " +
                    response.status
                );
            }

            const data = await response.json();

            setBackendStatus(
                data.status === "UP"
                    ? "Connected"
                    : "Backend responded"
            );

        } catch (error) {

            console.error(error);

            setBackendStatus(
                "Backend connection failed"
            );
        }
    };

    // ==========================================
    // LOAD QUESTION PAPERS
    // ==========================================

    const loadPapers = async () => {

        try {

            const token = getToken();

            if (!token) {
                setPapers([]);
                return;
            }

            const response = await fetch(
                BACKEND_URL + "/api/papers",
                {
                    method: "GET",
                    headers: {
                        Authorization:
                            "Bearer " + token
                    }
                }
            );

            if (!response.ok) {
                throw new Error(
                    "Paper API failed: " +
                    response.status
                );
            }

            const data =
                await response.json();

            setPapers(
                Array.isArray(data)
                    ? data
                    : []
            );

            setError("");

        } catch (error) {

            console.error(error);

            setError(
                "Unable to load question papers."
            );

            setPapers([]);
        }
    };

    // ==========================================
    // LOAD SECURITY THREATS + DASHBOARD
    // ==========================================

    const loadThreats = async () => {

        try {

            const token = getToken();

            if (!token) {
                setThreats([]);
                setSecurityDashboard(null);
                return;
            }

            const headers = {
                Authorization:
                    "Bearer " + token,

                "Content-Type":
                    "application/json"
            };

            // ==========================================
            // LOAD THREATS
            // ==========================================

            const threatResponse =
                await fetch(
                    BACKEND_URL +
                    "/api/security/threat-status/all",
                    {
                        method: "GET",
                        headers: headers
                    }
                );

            const threatData =
                await threatResponse.json();

            if (!threatResponse.ok) {

                throw new Error(
                    threatData.message ||
                    "Threat API failed"
                );
            }

            setThreats(
                Array.isArray(threatData)
                    ? threatData
                    : []
            );

            // ==========================================
            // LOAD SECURITY DASHBOARD
            // ==========================================

            const dashboardResponse =
                await fetch(
                    BACKEND_URL +
                    "/api/security/threat-status/dashboard",
                    {
                        method: "GET",
                        headers: headers
                    }
                );

            const dashboardData =
                await dashboardResponse.json();

            if (!dashboardResponse.ok) {

                throw new Error(
                    dashboardData.message ||
                    "Security dashboard API failed"
                );
            }

            setSecurityDashboard(
                dashboardData
            );

            setError("");

        } catch (error) {

            console.error(
                "Security API error:",
                error
            );

            setThreats([]);
            setSecurityDashboard(null);
        }
    };

    // ==========================================
    // MFA REQUIRED
    // ==========================================

    const handleMfaRequired = (
        userEmail
    ) => {

        setEmail(userEmail);

        setScreen("mfa");
    };

    // ==========================================
    // LOGIN SUCCESS
    // ==========================================

    const handleLoginSuccess = () => {

        setScreen("dashboard");

        loadPapers();

        loadThreats();
    };

    // ==========================================
    // LOGOUT
    // ==========================================

    const handleLogout = () => {

        localStorage.removeItem(
            "examguard_token"
        );

        localStorage.removeItem(
            "examguard_user"
        );

        setPapers([]);

        setThreats([]);

        setSecurityDashboard(null);

        setEmail("");

        setSelectedPaper(null);

        setScreen("login");
    };

    // ==========================================
    // PAPER CREATED
    // ==========================================

    const handlePaperCreated = () => {

        loadPapers();
    };

    // ==========================================
    // PAPER WORKFLOW ACTION
    // ==========================================

    const performPaperAction = async (
        paperId,
        action
    ) => {

        try {

            setActionMessage("");

            setError("");

            const token = getToken();

            const response =
                await fetch(
                    `${BACKEND_URL}/api/papers/${paperId}/${action}`,
                    {
                        method: "POST",

                        headers: {
                            Authorization:
                                "Bearer " + token
                        }
                    }
                );

            const text =
                await response.text();

            if (!response.ok) {

                throw new Error(
                    text ||
                    `Action failed with status ${response.status}`
                );
            }

            setActionMessage(
                `Paper ${action} operation completed successfully.`
            );

            await loadPapers();

        } catch (error) {

            console.error(
                "Paper action error:",
                error
            );

            setError(
                error.message ||
                "Paper action failed."
            );
        }
    };

// ==========================================
// VIEW SECURE PAPER CONTENT
// ==========================================

    const viewSecureContent = async (
        paperId
    ) => {

        try {

            setLoadingContent(true);

            setError("");

            setActionMessage("");

            setSelectedPaper(null);

            const token = getToken();

            if (!token) {

                throw new Error(
                    "Authentication token not found. Please login again."
                );
            }

            const response =
                await fetch(
                    `${BACKEND_URL}/api/papers/${paperId}/content`,
                    {
                        method: "GET",

                        headers: {
                            Authorization:
                                "Bearer " + token
                        }
                    }
                );

            const data =
                await response.json();

            if (!response.ok) {

                throw new Error(
                    data.message ||
                    `Unable to access secure content. Status: ${response.status}`
                );
            }

            setSelectedPaper(data);

            setActionMessage(
                "Secure question paper content accessed successfully."
            );

        } catch (error) {

            console.error(
                "Secure content error:",
                error
            );

            setError(
                error.message ||
                "Unable to access secure paper content."
            );

        } finally {

            setLoadingContent(false);
        }
    };

// ==========================================
// LOGIN SCREEN
// ==========================================

    if (screen === "login") {

        return (
            <Login
                onMfaRequired={
                    handleMfaRequired
                }
            />
        );
    }

// ==========================================
// MFA SCREEN
// ==========================================

    if (screen === "mfa") {

        return (
            <MfaVerify
                email={email}
                onLoginSuccess={
                    handleLoginSuccess
                }
            />
        );
    }

// ==========================================
// USER DATA
// ==========================================

    const userData =
        JSON.parse(
            localStorage.getItem(
                "examguard_user"
            ) || "{}"
        );

    const role =
        userData.role || "";

// ==========================================
// DASHBOARD
// ==========================================

    return (

        <div
            style={{
                minHeight: "100vh",
                background: "#f4f7fb",
                fontFamily:
                    "Arial, sans-serif",
                padding: "30px"
            }}
        >

            <div
                style={{
                    maxWidth: "1100px",
                    margin: "0 auto"
                }}
            >

                {/* ==========================================
                    HEADER
                ========================================== */}

                <div
                    style={{
                        background: "#111827",
                        color: "white",
                        padding: "25px",
                        borderRadius: "12px",
                        marginBottom: "25px",
                        display: "flex",
                        justifyContent:
                            "space-between",
                        alignItems: "center"
                    }}
                >

                    <div>

                        <h1
                            style={{
                                margin: 0
                            }}
                        >
                            ExamGuard-X
                        </h1>

                        <p
                            style={{
                                marginBottom: 0
                            }}
                        >
                            Secure Examination Paper
                            Management System
                        </p>

                    </div>

                    <button
                        onClick={
                            handleLogout
                        }
                        style={{
                            padding:
                                "10px 18px",
                            background:
                                "#dc2626",
                            color: "white",
                            border: "none",
                            borderRadius:
                                "7px",
                            cursor:
                                "pointer"
                        }}
                    >
                        Logout
                    </button>

                </div>

                {/* ==========================================
                    USER
                ========================================== */}

                <div
                    style={{
                        background: "white",
                        padding: "20px",
                        borderRadius: "12px",
                        marginBottom: "25px",
                        boxShadow:
                            "0 2px 8px rgba(0,0,0,0.08)"
                    }}
                >

                    <h2>
                        Welcome,{" "}
                        {userData.name ||
                            "User"}
                    </h2>

                    <p>
                        <strong>
                            Email:
                        </strong>{" "}
                        {userData.email}
                    </p>

                    <p>
                        <strong>
                            Role:
                        </strong>{" "}
                        {role}
                    </p>

                    <p>
                        <strong>
                            MFA:
                        </strong>{" "}
                        Verified
                    </p>

                </div>

                {/* ==========================================
                    BACKEND
                ========================================== */}

                <div
                    style={{
                        background: "white",
                        padding: "20px",
                        borderRadius: "12px",
                        marginBottom: "25px",
                        boxShadow:
                            "0 2px 8px rgba(0,0,0,0.08)"
                    }}
                >

                    <h2>
                        Backend Connection
                    </h2>

                    <p>
                        Spring Boot Status:{" "}
                        <strong>
                            {backendStatus}
                        </strong>
                    </p>

                    <p>
                        Backend URL:{" "}
                        <code>
                            {BACKEND_URL}
                        </code>
                    </p>

                </div>

                {/* ==========================================
                    CREATE PAPER
                ========================================== */}

                {(role === "ADMIN" ||
                    role === "EXAMINER") && (

                    <CreatePaper
                        onCreated={
                            handlePaperCreated
                        }
                    />

                )}

                {/* ==========================================
                    SUCCESS MESSAGE
                ========================================== */}

                {actionMessage && (

                    <div
                        style={{
                            background:
                                "#dcfce7",
                            color:
                                "#166534",
                            padding:
                                "15px",
                            borderRadius:
                                "8px",
                            marginTop:
                                "20px"
                        }}
                    >
                        {actionMessage}
                    </div>

                )}

                {/* ==========================================
                    ERROR MESSAGE
                ========================================== */}

                {error && (

                    <div
                        style={{
                            background:
                                "#fee2e2",
                            color:
                                "#991b1b",
                            padding:
                                "15px",
                            borderRadius:
                                "8px",
                            marginTop:
                                "20px"
                        }}
                    >
                        {error}
                    </div>

                )}

                {/* ==========================================
                    QUESTION PAPERS
                ========================================== */}

                <div
                    style={{
                        background: "white",
                        padding: "20px",
                        borderRadius: "12px",
                        marginTop: "25px",
                        marginBottom: "25px",
                        boxShadow:
                            "0 2px 8px rgba(0,0,0,0.08)"
                    }}
                >

                    <h2>
                        Question Papers
                    </h2>

                    {papers.length === 0 ? (

                        <p>
                            No question papers found.
                        </p>

                    ) : (

                        papers.map(
                            (paper) => (

                                <div
                                    key={paper.id}
                                    style={{
                                        border:
                                            "1px solid #e5e7eb",
                                        borderRadius:
                                            "10px",
                                        padding:
                                            "18px",
                                        marginBottom:
                                            "15px"
                                    }}
                                >

                                    <h3
                                        style={{
                                            marginTop:
                                                0
                                        }}
                                    >
                                        {paper.title}
                                    </h3>

                                    <p>
                                        <strong>
                                            Subject:
                                        </strong>{" "}
                                        {paper.subject}
                                    </p>

                                    <p>
                                        <strong>
                                            Exam:
                                        </strong>{" "}
                                        {paper.examName}
                                    </p>

                                    <p>
                                        <strong>
                                            Status:
                                        </strong>{" "}
                                        {paper.status}
                                    </p>

                                    <p>
                                        <strong>
                                            Paper ID:
                                        </strong>{" "}
                                        {paper.id}
                                    </p>

                                    <p>
                                        <strong>
                                            Integrity:
                                        </strong>{" "}
                                        {paper.contentHash
                                            ? "Protected"
                                            : "Not available"}
                                    </p>

                                    {/* SUBMIT */}

                                    {paper.status ===
                                        "DRAFT" &&
                                        (role ===
                                            "ADMIN" ||
                                            role ===
                                            "EXAMINER") && (

                                            <button
                                                onClick={() =>
                                                    performPaperAction(
                                                        paper.id,
                                                        "submit"
                                                    )
                                                }
                                                style={{
                                                    padding:
                                                        "10px 16px",
                                                    background:
                                                        "#2563eb",
                                                    color:
                                                        "white",
                                                    border:
                                                        "none",
                                                    borderRadius:
                                                        "7px",
                                                    cursor:
                                                        "pointer",
                                                    marginRight:
                                                        "10px"
                                                }}
                                            >
                                                Submit for Approval
                                            </button>

                                        )}

                                    {/* APPROVE */}

                                    {paper.status ===
                                        "PENDING_APPROVAL" &&
                                        (role ===
                                            "ADMIN" ||
                                            role ===
                                            "EXAM_OFFICER") && (

                                            <button
                                                onClick={() =>
                                                    performPaperAction(
                                                        paper.id,
                                                        "approve"
                                                    )
                                                }
                                                style={{
                                                    padding:
                                                        "10px 16px",
                                                    background:
                                                        "#16a34a",
                                                    color:
                                                        "white",
                                                    border:
                                                        "none",
                                                    borderRadius:
                                                        "7px",
                                                    cursor:
                                                        "pointer",
                                                    marginRight:
                                                        "10px"
                                                }}
                                            >
                                                Approve Paper
                                            </button>

                                        )}

                                    {/* RELEASE */}

                                    {paper.status ===
                                        "APPROVED" &&
                                        (role ===
                                            "ADMIN" ||
                                            role ===
                                            "EXAM_OFFICER") && (

                                            <button
                                                onClick={() =>
                                                    performPaperAction(
                                                        paper.id,
                                                        "release"
                                                    )
                                                }
                                                style={{
                                                    padding:
                                                        "10px 16px",
                                                    background:
                                                        "#7c3aed",
                                                    color:
                                                        "white",
                                                    border:
                                                        "none",
                                                    borderRadius:
                                                        "7px",
                                                    cursor:
                                                        "pointer",
                                                    marginRight:
                                                        "10px"
                                                }}
                                            >
                                                Release Paper
                                            </button>

                                        )}

                                    {/* SECURE CONTENT */}

                                    {(paper.status ===
                                        "RELEASED" ||
                                        role ===
                                        "ADMIN") && (

                                        <button
                                            onClick={() =>
                                                viewSecureContent(
                                                    paper.id
                                                )
                                            }
                                            disabled={
                                                loadingContent
                                            }
                                            style={{
                                                padding:
                                                    "10px 16px",
                                                background:
                                                    "#111827",
                                                color:
                                                    "white",
                                                border:
                                                    "none",
                                                borderRadius:
                                                    "7px",
                                                cursor:
                                                    "pointer",
                                                marginTop:
                                                    "10px"
                                            }}
                                        >
                                            {loadingContent
                                                ? "Loading..."
                                                : "View Secure Content"}
                                        </button>

                                    )}

                                    {/* RELEASED */}

                                    {paper.status ===
                                        "RELEASED" && (

                                            <div
                                                style={{
                                                    marginTop:
                                                        "12px",
                                                    padding:
                                                        "10px",
                                                    background:
                                                        "#dcfce7",
                                                    color:
                                                        "#166534",
                                                    borderRadius:
                                                        "7px",
                                                    fontWeight:
                                                        "bold"
                                                }}
                                            >
                                                ✓ Paper Released
                                            </div>

                                        )}

                                </div>

                            )
                        )

                    )}

                </div>

                {/* ==========================================
                    SECURE CONTENT
                ========================================== */}

                {selectedPaper && (

                    <div
                        style={{
                            background: "#fff",
                            padding: "25px",
                            borderRadius:
                                "12px",
                            marginBottom:
                                "25px",
                            border:
                                "2px solid #111827",
                            boxShadow:
                                "0 2px 10px rgba(0,0,0,0.1)"
                        }}
                    >

                        <h2>
                            🔐 Secure Question Paper
                        </h2>

                        <p>
                            <strong>
                                Paper ID:
                            </strong>{" "}
                            {selectedPaper.id}
                        </p>

                        <p>
                            <strong>
                                Title:
                            </strong>{" "}
                            {selectedPaper.title}
                        </p>

                        <p>
                            <strong>
                                Subject:
                            </strong>{" "}
                            {selectedPaper.subject}
                        </p>

                        <p>
                            <strong>
                                Exam:
                            </strong>{" "}
                            {selectedPaper.examName}
                        </p>

                        <hr />

                        <h3>
                            Decrypted Content
                        </h3>

                        <div
                            style={{
                                background:
                                    "#f9fafb",
                                padding:
                                    "20px",
                                borderRadius:
                                    "8px",
                                whiteSpace:
                                    "pre-wrap",
                                lineHeight:
                                    "1.7",
                                border:
                                    "1px solid #e5e7eb"
                            }}
                        >
                            {selectedPaper.content}
                        </div>

                    </div>

                )}

                {/* ==========================================
                    SECURITY DASHBOARD
                ========================================== */}

                <div
                    style={{
                        background: "white",
                        padding: "20px",
                        borderRadius: "12px",
                        marginBottom: "25px",
                        boxShadow:
                            "0 2px 8px rgba(0,0,0,0.08)"
                    }}
                >

                    <h2>
                        Security Dashboard
                    </h2>

                    <div
                        style={{
                            display: "grid",
                            gridTemplateColumns:
                                "repeat(auto-fit, minmax(170px, 1fr))",
                            gap: "15px",
                            marginTop: "20px"
                        }}
                    >

                        {/* TOTAL */}

                        <div
                            style={{
                                padding: "20px",
                                borderRadius: "10px",
                                background: "#eff6ff",
                                border:
                                    "1px solid #bfdbfe"
                            }}
                        >

                            <p>
                                Total Threats
                            </p>

                            <h2>
                                {securityDashboard
                                        ?.totalThreats ??
                                    0}
                            </h2>

                        </div>

                        {/* CRITICAL */}

                        <div
                            style={{
                                padding: "20px",
                                borderRadius: "10px",
                                background: "#fef2f2",
                                border:
                                    "1px solid #fecaca"
                            }}
                        >

                            <p>
                                Critical
                            </p>

                            <h2>
                                {securityDashboard
                                        ?.criticalThreats ??
                                    0}
                            </h2>

                        </div>

                        {/* HIGH */}

                        <div
                            style={{
                                padding: "20px",
                                borderRadius: "10px",
                                background: "#fff7ed",
                                border:
                                    "1px solid #fed7aa"
                            }}
                        >

                            <p>
                                High
                            </p>

                            <h2>
                                {securityDashboard
                                        ?.highThreats ??
                                    0}
                            </h2>

                        </div>

                        {/* MEDIUM */}

                        <div
                            style={{
                                padding: "20px",
                                borderRadius: "10px",
                                background: "#fefce8",
                                border:
                                    "1px solid #fde68a"
                            }}
                        >

                            <p>
                                Medium
                            </p>

                            <h2>
                                {securityDashboard
                                        ?.mediumThreats ??
                                    0}
                            </h2>

                        </div>

                        {/* LOW */}

                        <div
                            style={{
                                padding: "20px",
                                borderRadius: "10px",
                                background: "#f0fdf4",
                                border:
                                    "1px solid #bbf7d0"
                            }}
                        >

                            <p>
                                Low
                            </p>

                            <h2>
                                {securityDashboard
                                        ?.lowThreats ??
                                    0}
                            </h2>

                        </div>

                        {/* AVERAGE RISK SCORE */}

                        <div
                            style={{
                                padding: "20px",
                                borderRadius: "10px",
                                background: "#f5f3ff",
                                border:
                                    "1px solid #ddd6fe"
                            }}
                        >

                            <p>
                                Average Risk Score
                            </p>

                            <h2>
                                {securityDashboard
                                        ?.averageRiskScore
                                        ?.toFixed(1) ??
                                    "0.0"}
                            </h2>

                        </div>

                    </div>

                </div>

                {/* ==========================================
                    SECURITY THREATS
                ========================================== */}

                <div
                    style={{
                        background: "white",
                        padding: "20px",
                        borderRadius: "12px",
                        boxShadow:
                            "0 2px 8px rgba(0,0,0,0.08)"
                    }}
                >

                    <h2>
                        Security Threats
                    </h2>

                    {threats.length === 0 ? (

                        <p>
                            No security threats found.
                        </p>

                    ) : (

                        threats.map(
                            (threat, index) => (

                                <div
                                    key={
                                        threat.id ||
                                        index
                                    }
                                    style={{
                                        border:
                                            "1px solid #fecaca",
                                        background:
                                            "#fff7f7",
                                        borderRadius:
                                            "10px",
                                        padding:
                                            "15px",
                                        marginBottom:
                                            "10px"
                                    }}
                                >

                                    <p>
                                        <strong>
                                            Threat:
                                        </strong>{" "}
                                        {threat.message ||
                                            threat.eventType ||
                                            "Security threat detected"}
                                    </p>

                                    <p>
                                        <strong>
                                            User:
                                        </strong>{" "}
                                        {threat.identifier ||
                                            threat.username ||
                                            "Unknown"}
                                    </p>

                                    <p>
                                        <strong>
                                            Failed Attempts:
                                        </strong>{" "}
                                        {threat.failedAttempts ??
                                            0}
                                    </p>

                                    <p>
                                        <strong>
                                            Severity:
                                        </strong>{" "}
                                        {threat.severity ||
                                            "UNKNOWN"}
                                    </p>

                                    <p>
                                        <strong>
                                            Risk Score:
                                        </strong>{" "}
                                        {threat.riskScore ??
                                            0}
                                    </p>

                                </div>

                            )
                        )

                    )}

                </div>

            </div>

        </div>
    );
}

export default App;
