
import { useEffect, useState } from "react";
import Login from "./components/login";
import MfaVerify from "./components/MfaVerify";
import CreatePaper from "./components/CreatePaper";
import OnlineExam from "./components/OnlineExam";
import OfflineExam from "./components/OfflineExam";

const BACKEND_URL = "http://localhost:8080";

function App() {
    const [screen, setScreen] = useState("login");
    const [email, setEmail] = useState("");

    const [backendStatus, setBackendStatus] = useState("Checking...");

    const [systemHealth, setSystemHealth] = useState({
        backend: "UNKNOWN",
        database: "UNKNOWN",
        redis: "UNKNOWN",
        kafka: "UNKNOWN",
        aiService: "UNKNOWN"
    });

    const [healthLoading, setHealthLoading] = useState(false);

    const [papers, setPapers] = useState([]);
    const [threats, setThreats] = useState([]);

    const [securityDashboard, setSecurityDashboard] = useState(null);

    const [error, setError] = useState("");
    const [actionMessage, setActionMessage] = useState("");

    const [selectedPaper, setSelectedPaper] = useState(null);

    const [loadingContent, setLoadingContent] = useState(false);
    const [activePage, setActivePage] = useState("Dashboard");
    const [darkMode, setDarkMode] = useState(false);

    const [originalFile, setOriginalFile] = useState(null);
    const [suspectedFile, setSuspectedFile] = useState(null);
    const [detectionResult, setDetectionResult] = useState(null);
    const [detectionLoading, setDetectionLoading] = useState(false);

    useEffect(() => {
        checkBackend();
        checkSystemHealth();
    }, []);

    const getToken = () => {
        return localStorage.getItem("examguard_token");
    };

    const checkBackend = async () => {
        try {
            const response = await fetch(BACKEND_URL + "/");

            if (!response.ok) {
                throw new Error("Backend returned status " + response.status);
            }

            const data = await response.json();

            setBackendStatus(
                data.status === "UP" ? "Connected" : "Backend responded"
            );
        } catch (error) {
            console.error(error);
            setBackendStatus("Backend connection failed");
        }
    };

    const checkSystemHealth = async () => {
        setHealthLoading(true);

        try {
            const response = await fetch(
                BACKEND_URL + "/api/system/health"
            );

            if (!response.ok) {
                throw new Error(
                    "Health API returned status " + response.status
                );
            }

            const data = await response.json();

            setSystemHealth({
                backend: data.backend || "UNKNOWN",
                database: data.database || "UNKNOWN",
                redis: data.redis || "UNKNOWN",
                kafka: data.kafka || "UNKNOWN",
                aiService: data.aiService || "UNKNOWN"
            });
        } catch (error) {
            console.error("System health error:", error);

            setSystemHealth({
                backend: "UNKNOWN",
                database: "UNKNOWN",
                redis: "UNKNOWN",
                kafka: "UNKNOWN",
                aiService: "UNKNOWN"
            });
        } finally {
            setHealthLoading(false);
        }
    };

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
                        Authorization: "Bearer " + token
                    }
                }
            );

            if (!response.ok) {
                throw new Error("Paper API failed: " + response.status);
            }

            const data = await response.json();

            setPapers(Array.isArray(data) ? data : []);
            setError("");
        } catch (error) {
            console.error(error);
            setError("Unable to load question papers.");
            setPapers([]);
        }
    };

    const loadThreats = async () => {
        try {
            const token = getToken();

            if (!token) {
                setThreats([]);
                setSecurityDashboard(null);
                return;
            }

            const headers = {
                Authorization: "Bearer " + token,
                "Content-Type": "application/json"
            };

            const threatResponse = await fetch(
                BACKEND_URL + "/api/security/threat-status/all",
                {
                    method: "GET",
                    headers
                }
            );

            const threatData = await threatResponse.json();

            if (!threatResponse.ok) {
                throw new Error(
                    threatData.message || "Threat API failed"
                );
            }

            setThreats(
                Array.isArray(threatData) ? threatData : []
            );

            const dashboardResponse = await fetch(
                BACKEND_URL + "/api/security/threat-status/dashboard",
                {
                    method: "GET",
                    headers
                }
            );

            const dashboardData = await dashboardResponse.json();

            if (!dashboardResponse.ok) {
                throw new Error(
                    dashboardData.message ||
                    "Security dashboard API failed"
                );
            }

            setSecurityDashboard(dashboardData);
            setError("");
        } catch (error) {
            console.error("Security API error:", error);
            setThreats([]);
            setSecurityDashboard(null);
        }
    };

    const handleMfaRequired = (userEmail) => {
        setEmail(userEmail);
        setScreen("mfa");
    };

    const handleLoginSuccess = () => {
        setScreen("dashboard");
        loadPapers();
        loadThreats();
        checkSystemHealth();
    };

    const handleLogout = () => {
        localStorage.removeItem("examguard_token");
        localStorage.removeItem("examguard_user");

        setPapers([]);
        setThreats([]);
        setSecurityDashboard(null);
        setEmail("");
        setSelectedPaper(null);
        setDetectionResult(null);
        setOriginalFile(null);
        setSuspectedFile(null);
        setScreen("login");
    };

    const handlePaperCreated = () => {
        loadPapers();
    };

    const performPaperAction = async (paperId, action) => {
        try {
            setActionMessage("");
            setError("");

            const token = getToken();

            const response = await fetch(
                `${BACKEND_URL}/api/papers/${paperId}/${action}`,
                {
                    method: "POST",
                    headers: {
                        Authorization: "Bearer " + token
                    }
                }
            );

            const text = await response.text();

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
            console.error("Paper action error:", error);
            setError(error.message || "Paper action failed.");
        }
    };

    const viewSecureContent = async (paperId) => {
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

            const response = await fetch(
                `${BACKEND_URL}/api/papers/${paperId}/content`,
                {
                    method: "GET",
                    headers: {
                        Authorization: "Bearer " + token
                    }
                }
            );

            const data = await response.json();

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
            console.error("Secure content error:", error);
            setError(
                error.message || "Unable to access secure paper content."
            );
        } finally {
            setLoadingContent(false);
        }
    };

    const detectPaperLeak = async () => {
        if (!originalFile || !suspectedFile) {
            setError("Please upload both PDF files.");
            return;
        }

        if (
            !originalFile.name.toLowerCase().endsWith(".pdf") ||
            !suspectedFile.name.toLowerCase().endsWith(".pdf")
        ) {
            setError("Only PDF files are allowed.");
            return;
        }

        if (
            originalFile.size > 10 * 1024 * 1024 ||
            suspectedFile.size > 10 * 1024 * 1024
        ) {
            setError("Each PDF must be smaller than 10 MB.");
            return;
        }

        try {
            setDetectionLoading(true);
            setDetectionResult(null);
            setError("");
            setActionMessage("");

            const formData = new FormData();

            formData.append("original_file", originalFile);
            formData.append("suspected_file", suspectedFile);

            const response = await fetch(
                `${BACKEND_URL}/api/ai/detect-leak`,
                {
                    method: "POST",
                    body: formData
                }
            );

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.detail ||
                    data.error ||
                    data.message ||
                    "Leak detection failed."
                );
            }

            setDetectionResult(data);
            setActionMessage("PDF analysis completed successfully.");
        } catch (error) {
            console.error("Leak detection error:", error);
            setError(error.message || "Unable to analyze PDF files.");
        } finally {
            setDetectionLoading(false);
        }
    };

    if (screen === "login") {
        return <Login onMfaRequired={handleMfaRequired} />;
    }

    if (screen === "mfa") {
        return (
            <MfaVerify
                email={email}
                onLoginSuccess={handleLoginSuccess}
            />
        );
    }

    const userData = JSON.parse(
        localStorage.getItem("examguard_user") || "{}"
    );

    const role = userData.role || "USER";
    const totalPapers = papers.length;

    const activeExams = Array.isArray(
        securityDashboard?.activeExams
    )
        ? securityDashboard.activeExams.length
        : (
            typeof securityDashboard?.activeExams === "number"
                ? securityDashboard.activeExams
                : 0
        );

    const alertCount = threats.length;

    const countStatus = (status) =>
        papers.filter(
            p => String(p.status || "").toUpperCase() === status
        ).length;

    const potentialLeaks = threats.filter(
        t => /LEAK|PAPER|CONTENT/i.test(
            `${t.eventType || ""} ${t.description || ""}`
        )
    ).length;

    const draftCount = countStatus("DRAFT");
    const pendingCount = countStatus("PENDING_APPROVAL");
    const approvedCount = countStatus("APPROVED");
    const releasedCount = countStatus("RELEASED");

    const statusTotal = Math.max(
        1,
        draftCount + pendingCount + approvedCount + releasedCount
    );

    const draftEnd = draftCount / statusTotal * 100;
    const pendingEnd =
        draftEnd + pendingCount / statusTotal * 100;
    const approvedEnd =
        pendingEnd + approvedCount / statusTotal * 100;

    const nav = [
        ["Dashboard", "▦"],
        ["Paper Management", "▤"],
        ["Exams", "▣"],
        ["Online Exam", "▱"],
        ["Offline Exam", "▧"],
        ["Leak Detection", "⌕"],
        ["Investigation", "⌘"],
        ["Audit Logs", "◷"],
        ["Reports", "▥"],
        ["Settings", "⚙"]
    ];

    const showPaperPage = activePage === "Paper Management";

    const showThreatPage = [
        "Investigation",
        "Audit Logs",
        "Reports"
    ].includes(activePage);

    const showOnlineExamPage = [
        "Exams",
        "Online Exam"
    ].includes(activePage);

    return (
        <div className={`eg-app ${darkMode ? "eg-dark" : ""}`}>

            <aside className="eg-sidebar">
                <div className="eg-brand">
                    <div className="eg-brand-logo">⬡</div>
                    <div>
                        <strong>ExamGuard-<span>X</span></strong>
                        <small>
                            Secure Exams · Detect Leaks · Ensure Fairness
                        </small>
                    </div>
                </div>

                <nav className="eg-nav">
                    {nav.map(([label, icon]) => (
                        <button
                            key={label}
                            className={`eg-nav-item ${
                                activePage === label ? "active" : ""
                            }`}
                            onClick={() => {
                                setActivePage(label);
                                setError("");
                                setActionMessage("");
                            }}
                        >
                            <span>{icon}</span>
                            {label}
                        </button>
                    ))}
                </nav>

                <div className="eg-sidebar-bottom">
                    <div className="eg-secure">
                        <span>✓</span>
                        <div>
                            <b>System Status</b>
                            <small>{backendStatus}</small>
                        </div>
                    </div>

                    <small className="eg-version">
                        Version 1.0.0
                    </small>
                </div>
            </aside>

            <main className="eg-main">

                <header className="eg-topbar">
                    <label className="eg-search">
                        <span>⌕</span>
                        <input placeholder="Search papers, exams, or users..." />
                    </label>

                    <div className="eg-top-actions">
                        <button
                            className="eg-top-icon"
                            title="Security alerts"
                            onClick={() => setActivePage("Investigation")}
                        >
                            ♧<i>{alertCount}</i>
                        </button>

                        <button
                            className="eg-top-icon"
                            title="Toggle dark mode"
                            onClick={() => setDarkMode(v => !v)}
                        >
                            {darkMode ? "☀" : "☾"}
                        </button>

                        <div className="eg-profile">
                            <div className="eg-avatar">
                                {String(userData.name || "GT")
                                    .slice(0, 2)
                                    .toUpperCase()}
                            </div>

                            <div>
                                <b>{userData.name || "ExamGuard User"}</b>
                                <small>{role.replaceAll("_", " ")}</small>
                            </div>
                        </div>

                        <button
                            className="eg-logout"
                            onClick={handleLogout}
                        >
                            Logout
                        </button>
                    </div>
                </header>

                <div className="eg-content">

                    <div className="eg-welcome-row">
                        <div>
                            <h1>
                                {activePage === "Dashboard"
                                    ? `Welcome back, ${userData.name || "User"}!`
                                    : activePage}
                            </h1>

                            <p>
                                {activePage === "Dashboard"
                                    ? "Here's what's happening with your examination security system today."
                                    : "Manage and monitor your examination security workflows."}
                            </p>
                        </div>

                        <div className="eg-date">
                            ▦ &nbsp;
                            {new Date().toLocaleDateString("en-IN", {
                                weekday: "short",
                                day: "2-digit",
                                month: "short",
                                year: "numeric"
                            })}
                        </div>
                    </div>

                    {actionMessage && (
                        <div className="eg-message success">
                            {actionMessage}
                        </div>
                    )}

                    {error && (
                        <div className="eg-message error">
                            {error}
                        </div>
                    )}

                    {/* DASHBOARD */}

                    {activePage === "Dashboard" && (
                        <>
                            <section className="eg-stat-grid">
                                <Stat
                                    icon="▤"
                                    label="Total Papers Protected"
                                    value={totalPapers}
                                    tone="blue"
                                    foot="From question paper API"
                                />

                                <Stat
                                    icon="✓"
                                    label="Active Exams"
                                    value={activeExams}
                                    tone="green"
                                    foot="Available exam dashboard data"
                                />

                                <Stat
                                    icon="⚠"
                                    label="Security Alerts"
                                    value={alertCount}
                                    tone="red"
                                    foot="Threat records returned by API"
                                />

                                <Stat
                                    icon="♧"
                                    label="Potential Leaks"
                                    value={potentialLeaks}
                                    tone="orange"
                                    foot="Matching threat descriptions"
                                />

                                <Stat
                                    icon="♙"
                                    label="Suspicious Activities"
                                    value={alertCount}
                                    tone="purple"
                                    foot="Threat records returned by API"
                                />
                            </section>

                            <section className="eg-dashboard-grid">

                                <div className="eg-panel eg-activity">
                                    <PanelTitle
                                        title="Paper Activity Overview"
                                        subtitle="Current question paper workflow status"
                                    />

                                    <div className="eg-legend">
                                        <span>● Draft</span>
                                        <span>● Pending</span>
                                        <span>● Approved</span>
                                        <span>● Released</span>
                                    </div>

                                    <div className="eg-bars">
                                        {[
                                            ["Draft", "DRAFT", "bar-blue"],
                                            ["Pending approval", "PENDING_APPROVAL", "bar-green"],
                                            ["Approved", "APPROVED", "bar-orange"],
                                            ["Released", "RELEASED", "bar-purple"]
                                        ].map(([label, key, cls]) => {
                                            const n = countStatus(key);

                                            const max = Math.max(
                                                1,
                                                ...[
                                                    "DRAFT",
                                                    "PENDING_APPROVAL",
                                                    "APPROVED",
                                                    "RELEASED"
                                                ].map(countStatus)
                                            );

                                            return (
                                                <div className="eg-bar-row" key={key}>
                                                    <span>{label}</span>

                                                    <div className="eg-track">
                                                        <div
                                                            className={cls}
                                                            style={{
                                                                width: `${
                                                                    n
                                                                        ? Math.max(7, n / max * 100)
                                                                        : 0
                                                                }%`
                                                            }}
                                                        />
                                                    </div>

                                                    <b>{n}</b>
                                                </div>
                                            );
                                        })}
                                    </div>
                                </div>

                                <div className="eg-panel eg-status">
                                    <PanelTitle
                                        title="Papers by Status"
                                        subtitle="Live database distribution"
                                    />

                                    <div
                                        className="eg-donut"
                                        style={{
                                            background: `conic-gradient(
                                                #2879ed 0 ${draftEnd}%,
                                                #20b77d ${draftEnd}% ${pendingEnd}%,
                                                #f59e0b ${pendingEnd}% ${approvedEnd}%,
                                                #8b5cf6 ${approvedEnd}% 100%
                                            )`
                                        }}
                                    >
                                        <div>
                                            <b>{totalPapers}</b>
                                            <small>Total Papers</small>
                                        </div>
                                    </div>

                                    <div className="eg-status-legend">
                                        {[
                                            ["Draft", "DRAFT"],
                                            ["Pending", "PENDING_APPROVAL"],
                                            ["Approved", "APPROVED"],
                                            ["Released", "RELEASED"]
                                        ].map(([label, status], i) => (
                                            <div key={status}>
                                                <i className={`status-color c${i}`} />
                                                {label}
                                                <b>{countStatus(status)}</b>
                                            </div>
                                        ))}
                                    </div>
                                </div>

                                <div className="eg-panel eg-alerts">
                                    <PanelTitle
                                        title="Recent Security Alerts"
                                        subtitle="Latest events from security API"
                                        action="View all"
                                        onAction={() => setActivePage("Investigation")}
                                    />

                                    {threats.length ? (
                                        threats.slice(0, 5).map((t, i) => (
                                            <div
                                                className="eg-alert-row"
                                                key={t.id || i}
                                            >
                                                <span>⚠</span>

                                                <div>
                                                    <b>{t.eventType || "Security event"}</b>

                                                    <small>
                                                        {t.description ||
                                                            t.username ||
                                                            "Threat record returned by API"}
                                                    </small>

                                                    <em>
                                                        {t.severity || "Severity not supplied"}
                                                    </em>
                                                </div>
                                            </div>
                                        ))
                                    ) : (
                                        <Empty text="No security threat records are currently available." />
                                    )}
                                </div>

                                <div className="eg-panel eg-recent-papers">
                                    <PanelTitle
                                        title="Recent Papers"
                                        subtitle="Question paper repository"
                                        action="View all"
                                        onAction={() => setActivePage("Paper Management")}
                                    />

                                    <PaperTable
                                        papers={papers.slice(0, 5)}
                                        onView={viewSecureContent}
                                        onAction={performPaperAction}
                                        role={role}
                                        loading={loadingContent}
                                    />
                                </div>

                                <div className="eg-panel eg-exams">
                                    <PanelTitle
                                        title="Exam Sessions"
                                        subtitle="Online and offline examination sessions"
                                        action="Open exams"
                                        onAction={() => setActivePage("Online Exam")}
                                    />

                                    <Empty text="Open the Online Exam module to view and manage examination sessions." />
                                </div>
                            </section>

                            <section className="eg-bottom-grid">

                                <div className="eg-panel">
                                    <PanelTitle
                                        title="Quick Actions"
                                        subtitle="Common examination workflows"
                                    />

                                    <div className="eg-quick">
                                        <button
                                            className="q-blue"
                                            onClick={() => setActivePage("Paper Management")}
                                        >
                                            ⇧
                                            <small>Upload Question Paper</small>
                                        </button>

                                        <button
                                            className="q-green"
                                            onClick={() => setActivePage("Exams")}
                                        >
                                            ▣
                                            <small>Create New Exam</small>
                                        </button>

                                        <button
                                            className="q-purple"
                                            onClick={() => setActivePage("Leak Detection")}
                                        >
                                            ⌕
                                            <small>Run Leak Detection</small>
                                        </button>

                                        <button
                                            className="q-navy"
                                            onClick={() => setActivePage("Investigation")}
                                        >
                                            ⌘
                                            <small>View Investigation</small>
                                        </button>
                                    </div>
                                </div>

                                <div className="eg-panel">
                                    <PanelTitle
                                        title="System Health"
                                        subtitle="Live service connection overview"
                                        action={healthLoading ? "Checking..." : "Refresh"}
                                        onAction={checkSystemHealth}
                                    />

                                    <div className="eg-health-grid">
                                        <Health label="Backend" status={systemHealth.backend} />
                                        <Health label="Database" status={systemHealth.database} />
                                        <Health label="Redis" status={systemHealth.redis} />
                                        <Health label="Kafka" status={systemHealth.kafka} />
                                        <Health label="AI Service" status={systemHealth.aiService} />
                                    </div>

                                    <p className="eg-health-note">
                                        Service status is retrieved from the backend health API.
                                    </p>
                                </div>

                            </section>
                        </>
                    )}

                    {/* PAPER MANAGEMENT */}

                    {showPaperPage && (
                        <div className="eg-panel eg-page-panel">
                            <PanelTitle
                                title="Paper Management"
                                subtitle="Create, review and securely release question papers"
                            />

                            {(role === "ADMIN" || role === "EXAMINER") && (
                                <CreatePaper onCreated={handlePaperCreated} />
                            )}

                            <PaperTable
                                papers={papers}
                                onView={viewSecureContent}
                                onAction={performPaperAction}
                                role={role}
                                loading={loadingContent}
                            />
                        </div>
                    )}

                    {/* EXAMS AND ONLINE EXAM */}

                    {/* EXAMS AND ONLINE EXAM */}

                    {showOnlineExamPage && (
                        <div className="eg-panel eg-page-panel">
                            <OnlineExam
                                role={role}
                                backendUrl={BACKEND_URL}
                            />
                        </div>
                    )}

                    {/* OFFLINE EXAM */}

                    {activePage === "Offline Exam" && (
                        <div className="eg-panel eg-page-panel">
                            <OfflineExam />
                        </div>
                    )}


                    {/* AI LEAK DETECTION */}

                    {activePage === "Leak Detection" && (
                        <div className="eg-panel eg-page-panel">

                            <PanelTitle
                                title="AI-Powered Leak Detection"
                                subtitle="Compare original and suspected question papers using text similarity analysis."
                            />

                            <div style={{
                                display: "grid",
                                gridTemplateColumns: "repeat(auto-fit, minmax(260px, 1fr))",
                                gap: "20px",
                                marginTop: "25px"
                            }}>

                                <div style={{
                                    padding: "22px",
                                    border: "1px solid var(--border-color, #ddd)",
                                    borderRadius: "12px"
                                }}>
                                    <h3>Original Question Paper</h3>
                                    <p>Select the authentic question paper PDF.</p>

                                    <input
                                        type="file"
                                        accept=".pdf,application/pdf"
                                        onChange={(e) => {
                                            setOriginalFile(e.target.files?.[0] || null);
                                            setDetectionResult(null);
                                            setError("");
                                        }}
                                    />

                                    {originalFile && (
                                        <p style={{ marginTop: "12px" }}>
                                            Selected: {originalFile.name}
                                        </p>
                                    )}
                                </div>

                                <div style={{
                                    padding: "22px",
                                    border: "1px solid var(--border-color, #ddd)",
                                    borderRadius: "12px"
                                }}>
                                    <h3>Suspected Question Paper</h3>
                                    <p>Select the suspected leaked question paper PDF.</p>

                                    <input
                                        type="file"
                                        accept=".pdf,application/pdf"
                                        onChange={(e) => {
                                            setSuspectedFile(e.target.files?.[0] || null);
                                            setDetectionResult(null);
                                            setError("");
                                        }}
                                    />

                                    {suspectedFile && (
                                        <p style={{ marginTop: "12px" }}>
                                            Selected: {suspectedFile.name}
                                        </p>
                                    )}
                                </div>
                            </div>

                            <button
                                onClick={detectPaperLeak}
                                disabled={detectionLoading}
                                style={{
                                    marginTop: "25px",
                                    padding: "13px 24px",
                                    border: "none",
                                    borderRadius: "8px",
                                    background: detectionLoading ? "#64748b" : "#2879ed",
                                    color: "white",
                                    cursor: detectionLoading ? "wait" : "pointer",
                                    fontWeight: "600"
                                }}
                            >
                                {detectionLoading ? "Analyzing PDFs..." : "Analyze for Leak"}
                            </button>

                            {detectionLoading && (
                                <p style={{ marginTop: "15px" }}>
                                    AI service is extracting and comparing PDF text. Please wait.
                                </p>
                            )}

                            {detectionResult && (
                                <div style={{
                                    marginTop: "30px",
                                    padding: "24px",
                                    borderRadius: "12px",
                                    border: "1px solid #888"
                                }}>
                                    <h2>Leak Detection Results</h2>

                                    <div style={{
                                        display: "grid",
                                        gridTemplateColumns: "repeat(auto-fit, minmax(160px, 1fr))",
                                        gap: "15px",
                                        marginTop: "20px"
                                    }}>
                                        <div>
                                            <small>Similarity Percentage</small>
                                            <h2>{detectionResult.similarityPercentage}%</h2>
                                        </div>

                                        <div>
                                            <small>Risk Level</small>
                                            <h2 style={{
                                                color:
                                                    detectionResult.riskLevel === "HIGH"
                                                        ? "#dc2626"
                                                        : detectionResult.riskLevel === "MEDIUM"
                                                            ? "#d97706"
                                                            : "#16a34a"
                                            }}>
                                                {detectionResult.riskLevel}
                                            </h2>
                                        </div>

                                        <div>
                                            <small>Potential Leak</small>
                                            <h2>
                                                {detectionResult.potentialLeakDetected
                                                    ? "Detected"
                                                    : "Not Detected"}
                                            </h2>
                                        </div>
                                    </div>

                                    <hr style={{ margin: "20px 0" }} />

                                    <p>
                                        <b>Detection Method:</b>{" "}
                                        {detectionResult.detectionType}
                                    </p>

                                    <p>
                                        <b>Original PDF Pages:</b>{" "}
                                        {detectionResult.originalPages}
                                    </p>

                                    <p>
                                        <b>Suspected PDF Pages:</b>{" "}
                                        {detectionResult.suspectedPages}
                                    </p>

                                    <p>
                                        <b>Message:</b> {detectionResult.message}
                                    </p>

                                    <p style={{
                                        marginTop: "18px",
                                        fontSize: "13px",
                                        opacity: 0.8
                                    }}>
                                        Note: Similarity indicates textual resemblance,
                                        not definitive proof of question paper leakage.
                                        Results require human investigation.
                                    </p>

                                    <button
                                        onClick={() => {
                                            setOriginalFile(null);
                                            setSuspectedFile(null);
                                            setDetectionResult(null);
                                            setError("");
                                            setActionMessage("");
                                        }}
                                        style={{
                                            marginTop: "15px",
                                            padding: "10px 18px",
                                            border: "1px solid #888",
                                            borderRadius: "7px",
                                            background: "transparent",
                                            cursor: "pointer"
                                        }}
                                    >
                                        Clear Results
                                    </button>
                                </div>
                            )}
                        </div>
                    )}

                    {/* INVESTIGATION / AUDIT / REPORTS */}

                    {showThreatPage && (
                        <div className="eg-panel eg-page-panel">
                            <PanelTitle
                                title={activePage}
                                subtitle="Security events currently returned by the backend"
                            />

                            {threats.length ? (
                                <div className="eg-table-wrap">
                                    <table className="eg-table">
                                        <thead>
                                        <tr>
                                            <th>Event</th>
                                            <th>User</th>
                                            <th>Severity</th>
                                            <th>Risk score</th>
                                            <th>Detected at</th>
                                        </tr>
                                        </thead>

                                        <tbody>
                                        {threats.map((t, i) => (
                                            <tr key={t.id || i}>
                                                <td>{t.eventType || "Security event"}</td>
                                                <td>{t.username || "—"}</td>
                                                <td>{t.severity || "—"}</td>
                                                <td>{t.riskScore ?? "—"}</td>
                                                <td>
                                                    {t.detectedAt
                                                        ? new Date(t.detectedAt).toLocaleString()
                                                        : "—"}
                                                </td>
                                            </tr>
                                        ))}
                                        </tbody>
                                    </table>
                                </div>
                            ) : (
                                <Empty text="No threat records are available from the API." />
                            )}
                        </div>
                    )}

                    {/* OTHER MODULE PLACEHOLDERS */}

                    {!showPaperPage &&
                        !showThreatPage &&
                        !showOnlineExamPage &&
                        activePage !== "Offline Exam" &&
                        activePage !== "Leak Detection" &&
                        activePage !== "Dashboard" && (
                            <div className="eg-panel eg-page-panel">
                                <PanelTitle
                                    title={activePage}
                                    subtitle="ExamGuard-X module"
                                />

                                <Empty text="This module's dedicated workflow has not been connected yet. We will implement it in the next development steps." />
                            </div>
                        )}

                    {/* SECURE PAPER CONTENT MODAL */}

                    {selectedPaper && (
                        <div
                            className="eg-modal-backdrop"
                            onClick={() => setSelectedPaper(null)}
                        >
                            <div
                                className="eg-modal"
                                onClick={e => e.stopPropagation()}
                            >
                                <button
                                    className="eg-modal-close"
                                    onClick={() => setSelectedPaper(null)}
                                >
                                    ×
                                </button>

                                <h2>Secure Question Paper Content</h2>

                                <pre>
                                    {typeof selectedPaper === "string"
                                        ? selectedPaper
                                        : JSON.stringify(selectedPaper, null, 2)}
                                </pre>
                            </div>
                        </div>
                    )}

                    <footer className="eg-footer">
                        ExamGuard-X
                        <span> | </span>
                        Protecting the Integrity of Examinations
                    </footer>
                </div>
            </main>
        </div>
    );
}

// REUSABLE COMPONENTS

function Stat({ icon, label, value, tone, foot }) {
    return (
        <div className={`eg-stat ${tone}`}>
            <div className="eg-stat-icon">{icon}</div>

            <div>
                <small>{label}</small>
                <strong>{value}</strong>
                <em>{foot}</em>
            </div>
        </div>
    );
}

function PanelTitle({ title, subtitle, action, onAction }) {
    return (
        <div className="eg-panel-title">
            <div>
                <h2>{title}</h2>
                {subtitle && <p>{subtitle}</p>}
            </div>

            {action && (
                <button
                    onClick={onAction}
                    disabled={action === "Checking..."}
                >
                    {action} →
                </button>
            )}
        </div>
    );
}

function Empty({ text }) {
    return <div className="eg-empty">{text}</div>;
}

function Health({ label, status = "UNKNOWN" }) {
    const currentStatus = String(status).toUpperCase();

    const isUp = currentStatus === "UP";
    const isDown = currentStatus === "DOWN";

    return (
        <div className="eg-health">
            <span className={isUp ? "ok" : "unknown"}>
                {isUp ? "✓" : isDown ? "✕" : "·"}
            </span>

            <b>{label}</b>

            <small>
                {isUp
                    ? "Connected"
                    : isDown
                        ? "Disconnected"
                        : "Not verified"}
            </small>
        </div>
    );
}

function PaperTable({
                        papers,
                        onView,
                        onAction,
                        role,
                        loading
                    }) {
    if (!papers.length) {
        return (
            <Empty text="No question papers found. Create your first paper to get started." />
        );
    }

    return (
        <div className="eg-table-wrap">
            <table className="eg-table">
                <thead>
                <tr>
                    <th>Paper</th>
                    <th>Subject</th>
                    <th>Exam</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
                </thead>

                <tbody>
                {papers.map(p => (
                    <tr key={p.id}>
                        <td>
                            <b>{p.title || `Paper #${p.id}`}</b>
                            <small>ID: {p.id}</small>
                        </td>

                        <td>{p.subject || "—"}</td>
                        <td>{p.examName || "—"}</td>

                        <td>
                                <span className="eg-pill">
                                    {p.status || "UNKNOWN"}
                                </span>
                        </td>

                        <td>
                            <div className="eg-actions">
                                <button
                                    disabled={loading}
                                    onClick={() => onView(p.id)}
                                >
                                    View
                                </button>

                                {p.status === "DRAFT" &&
                                    ["ADMIN", "EXAMINER"].includes(role) && (
                                        <button
                                            onClick={() => onAction(p.id, "submit")}
                                        >
                                            Submit
                                        </button>
                                    )}

                                {p.status === "PENDING_APPROVAL" &&
                                    ["ADMIN", "EXAM_OFFICER"].includes(role) && (
                                        <button
                                            onClick={() => onAction(p.id, "approve")}
                                        >
                                            Approve
                                        </button>
                                    )}

                                {p.status === "APPROVED" &&
                                    ["ADMIN", "EXAM_OFFICER"].includes(role) && (
                                        <button
                                            onClick={() => onAction(p.id, "release")}
                                        >
                                            Release
                                        </button>
                                    )}
                            </div>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}

export default App;
