import { useEffect, useState } from "react";

const BACKEND_URL = "http://localhost:8080";

function ExamPage() {
    const [exams, setExams] = useState([]);
    const [selectedExam, setSelectedExam] = useState(null);
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState("");

    const token = localStorage.getItem("examguard_token");

    // ==========================================
    // LOAD EXAMS
    // ==========================================

    useEffect(() => {
        loadExams();
    }, []);

    const loadExams = async () => {
        try {
            setLoading(true);
            setMessage("");

            const response = await fetch(
                `${BACKEND_URL}/api/exams`,
                {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${token}`,
                        "Content-Type": "application/json"
                    }
                }
            );

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.message || "Unable to load exams"
                );
            }

            setExams(data);

        } catch (error) {
            console.error("Load exams error:", error);
            setMessage(error.message);
        } finally {
            setLoading(false);
        }
    };

    // ==========================================
    // START EXAM
    // ==========================================

    const startExam = async (examId) => {
        try {
            setMessage("");

            const response = await fetch(
                `${BACKEND_URL}/api/exam-attempts/start/${examId}`,
                {
                    method: "POST",
                    headers: {
                        Authorization: `Bearer ${token}`,
                        "Content-Type": "application/json"
                    }
                }
            );

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.message || "Unable to start exam"
                );
            }

            setSelectedExam(data);

            setMessage(
                "Exam attempt started successfully."
            );

        } catch (error) {
            console.error("Start exam error:", error);

            setMessage(
                error.message || "Unable to start exam."
            );
        }
    };

    // ==========================================
    // LOADING
    // ==========================================

    if (loading) {
        return (
            <div style={styles.center}>
                <div style={styles.loadingCard}>
                    <h2>ExamGuard-X</h2>
                    <p>Loading available exams...</p>
                </div>
            </div>
        );
    }

    // ==========================================
    // ACTIVE EXAM
    // ==========================================

    if (selectedExam) {
        return (
            <div style={styles.page}>

                <div style={styles.examHeader}>

                    <div>
                        <h1 style={styles.headerTitle}>
                            ExamGuard-X
                        </h1>

                        <p style={styles.headerSubtitle}>
                            Online Examination
                        </p>
                    </div>

                    <div style={styles.securityBadge}>
                        🔒 Secure Exam
                    </div>

                </div>

                <div style={styles.examContainer}>

                    <div style={styles.examInfo}>

                        <h2>Exam Started</h2>

                        <p>
                            Your examination attempt has
                            been successfully created.
                        </p>

                        <div style={styles.infoGrid}>

                            <div style={styles.infoCard}>
                                <span>Attempt ID</span>
                                <strong>
                                    {selectedExam.id}
                                </strong>
                            </div>

                            <div style={styles.infoCard}>
                                <span>Exam ID</span>
                                <strong>
                                    {selectedExam.examId}
                                </strong>
                            </div>

                            <div style={styles.infoCard}>
                                <span>Status</span>
                                <strong>
                                    {selectedExam.status}
                                </strong>
                            </div>

                        </div>

                        <div style={styles.notice}>

                            <strong>
                                ExamGuard-X Security Notice
                            </strong>

                            <p>
                                Your exam session is being
                                monitored for security
                                violations and suspicious
                                activity.
                            </p>

                        </div>

                        <button
                            style={styles.primaryButton}
                            onClick={() =>
                                alert(
                                    "Question interface will be connected next."
                                )
                            }
                        >
                            Continue to Questions →
                        </button>

                    </div>

                </div>

            </div>
        );
    }

    // ==========================================
    // EXAM LIST
    // ==========================================

    return (
        <div style={styles.page}>

            <div style={styles.header}>

                <div>
                    <h1 style={styles.title}>
                        ExamGuard-X
                    </h1>

                    <p style={styles.subtitle}>
                        Online Examination Portal
                    </p>
                </div>

                <button
                    style={styles.refreshButton}
                    onClick={loadExams}
                >
                    ↻ Refresh
                </button>

            </div>

            {message && (
                <div style={styles.message}>
                    {message}
                </div>
            )}

            <div style={styles.sectionHeader}>

                <div>
                    <h2>
                        Available Exams
                    </h2>

                    <p>
                        Select an examination to begin.
                    </p>
                </div>

                <div style={styles.examCount}>
                    {exams.length} Exams
                </div>

            </div>

            {exams.length === 0 ? (

                <div style={styles.emptyCard}>

                    <div style={styles.emptyIcon}>
                        📋
                    </div>

                    <h2>
                        No Exams Available
                    </h2>

                    <p>
                        There are currently no online
                        examinations available.
                    </p>

                </div>

            ) : (

                <div style={styles.examGrid}>

                    {exams.map((exam) => (

                        <div
                            key={exam.id}
                            style={styles.examCard}
                        >

                            <div style={styles.cardTop}>

                                <span style={styles.examIcon}>
                                    📝
                                </span>

                                <span
                                    style={{
                                        ...styles.status,
                                        ...(exam.status === "SCHEDULED"
                                            ? styles.scheduled
                                            : exam.status === "STARTED"
                                                ? styles.started
                                                : styles.otherStatus)
                                    }}
                                >
                                    {exam.status}
                                </span>

                            </div>

                            <h2 style={styles.examName}>
                                {exam.examName}
                            </h2>

                            <p style={styles.subject}>
                                {exam.subject}
                            </p>

                            {exam.description && (
                                <p style={styles.description}>
                                    {exam.description}
                                </p>
                            )}

                            <div style={styles.details}>

                                <div style={styles.detail}>
                                    <span>⏱</span>

                                    <div>
                                        <small>
                                            Duration
                                        </small>

                                        <strong>
                                            {exam.durationMinutes} min
                                        </strong>
                                    </div>
                                </div>

                                <div style={styles.detail}>
                                    <span>❓</span>

                                    <div>
                                        <small>
                                            Questions
                                        </small>

                                        <strong>
                                            {exam.totalQuestions}
                                        </strong>
                                    </div>
                                </div>

                            </div>

                            <div style={styles.timeBox}>

                                <div>
                                    <small>
                                        Start
                                    </small>

                                    <strong>
                                        {formatDate(
                                            exam.startTime
                                        )}
                                    </strong>
                                </div>

                                <div>
                                    <small>
                                        End
                                    </small>

                                    <strong>
                                        {formatDate(
                                            exam.endTime
                                        )}
                                    </strong>
                                </div>

                            </div>

                            <button
                                style={{
                                    ...styles.startButton,
                                    ...(exam.status !== "SCHEDULED"
                                        ? styles.disabledButton
                                        : {})
                                }}
                                onClick={() =>
                                    startExam(exam.id)
                                }
                                disabled={
                                    exam.status !== "SCHEDULED"
                                }
                            >
                                {exam.status === "SCHEDULED"
                                    ? "Start Exam"
                                    : "Exam Unavailable"}
                            </button>

                        </div>

                    ))}

                </div>

            )}

        </div>
    );
}

// ==========================================
// DATE FORMATTER
// ==========================================

function formatDate(date) {

    if (!date) {
        return "N/A";
    }

    try {
        return new Date(date).toLocaleString(
            "en-IN",
            {
                dateStyle: "medium",
                timeStyle: "short"
            }
        );
    } catch {
        return date;
    }
}

// ==========================================
// STYLES
// ==========================================

const styles = {

    page: {
        minHeight: "100vh",
        background: "#f4f7fb",
        padding: "30px",
        fontFamily: "Arial, Helvetica, sans-serif",
        boxSizing: "border-box"
    },

    center: {
        minHeight: "100vh",
        display: "flex",
        justifyContent: "center",
        alignItems: "center",
        background: "#f4f7fb"
    },

    loadingCard: {
        background: "#ffffff",
        padding: "40px",
        borderRadius: "16px",
        textAlign: "center",
        boxShadow: "0 10px 30px rgba(0,0,0,0.08)"
    },

    header: {
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        marginBottom: "35px"
    },

    title: {
        margin: 0,
        fontSize: "30px",
        color: "#111827"
    },

    subtitle: {
        marginTop: "6px",
        color: "#6b7280"
    },

    examHeader: {
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        background: "#111827",
        color: "white",
        padding: "25px 30px",
        borderRadius: "16px",
        marginBottom: "30px"
    },

    headerTitle: {
        margin: 0,
        fontSize: "30px",
        color: "white"
    },

    headerSubtitle: {
        marginTop: "6px",
        color: "#d1d5db"
    },

    securityBadge: {
        background: "#065f46",
        padding: "10px 16px",
        borderRadius: "20px",
        fontSize: "14px"
    },

    refreshButton: {
        border: "none",
        background: "#111827",
        color: "white",
        padding: "11px 18px",
        borderRadius: "8px",
        cursor: "pointer",
        fontSize: "14px"
    },

    message: {
        background: "#fff7ed",
        color: "#9a3412",
        padding: "14px 18px",
        borderRadius: "10px",
        marginBottom: "25px"
    },

    sectionHeader: {
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        marginBottom: "25px"
    },

    examCount: {
        background: "#e5e7eb",
        padding: "8px 14px",
        borderRadius: "20px",
        fontWeight: "bold"
    },

    examGrid: {
        display: "grid",
        gridTemplateColumns:
            "repeat(auto-fit, minmax(320px, 1fr))",
        gap: "25px"
    },

    examCard: {
        background: "#ffffff",
        padding: "25px",
        borderRadius: "16px",
        boxShadow:
            "0 8px 25px rgba(0,0,0,0.07)"
    },

    cardTop: {
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center"
    },

    examIcon: {
        fontSize: "28px"
    },

    status: {
        padding: "6px 10px",
        borderRadius: "20px",
        fontSize: "12px",
        fontWeight: "bold"
    },

    scheduled: {
        background: "#dcfce7",
        color: "#166534"
    },

    started: {
        background: "#dbeafe",
        color: "#1e40af"
    },

    otherStatus: {
        background: "#e5e7eb",
        color: "#374151"
    },

    examName: {
        marginBottom: "5px",
        marginTop: "18px"
    },

    subject: {
        color: "#2563eb",
        fontWeight: "bold"
    },

    description: {
        color: "#6b7280",
        lineHeight: "1.5"
    },

    details: {
        display: "grid",
        gridTemplateColumns: "1fr 1fr",
        gap: "12px",
        marginTop: "20px"
    },

    detail: {
        display: "flex",
        gap: "10px",
        alignItems: "center",
        background: "#f9fafb",
        padding: "12px",
        borderRadius: "10px"
    },

    timeBox: {
        marginTop: "15px",
        padding: "14px",
        background: "#f8fafc",
        borderRadius: "10px",
        display: "grid",
        gridTemplateColumns: "1fr 1fr",
        gap: "10px"
    },

    startButton: {
        width: "100%",
        marginTop: "20px",
        padding: "13px",
        border: "none",
        borderRadius: "9px",
        background: "#111827",
        color: "white",
        fontSize: "15px",
        fontWeight: "bold",
        cursor: "pointer"
    },

    disabledButton: {
        background: "#9ca3af",
        cursor: "not-allowed"
    },

    emptyCard: {
        background: "white",
        padding: "60px",
        borderRadius: "16px",
        textAlign: "center"
    },

    emptyIcon: {
        fontSize: "45px"
    },

    examContainer: {
        maxWidth: "1000px",
        margin: "0 auto"
    },

    examInfo: {
        background: "white",
        padding: "35px",
        borderRadius: "16px",
        boxShadow:
            "0 8px 25px rgba(0,0,0,0.07)"
    },

    infoGrid: {
        display: "grid",
        gridTemplateColumns:
            "repeat(auto-fit, minmax(200px, 1fr))",
        gap: "15px",
        marginTop: "25px"
    },

    infoCard: {
        background: "#f8fafc",
        padding: "18px",
        borderRadius: "10px"
    },

    notice: {
        marginTop: "25px",
        padding: "18px",
        background: "#eff6ff",
        borderRadius: "10px",
        color: "#1e3a8a"
    },

    primaryButton: {
        marginTop: "25px",
        padding: "14px 22px",
        border: "none",
        borderRadius: "9px",
        background: "#111827",
        color: "white",
        fontSize: "15px",
        fontWeight: "bold",
        cursor: "pointer"
    }
};

export default ExamPage;