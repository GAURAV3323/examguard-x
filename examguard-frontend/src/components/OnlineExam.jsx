
import { useCallback, useEffect, useState } from "react";

const API = "http://localhost:8080";

export default function OnlineExam({ role = "USER", backendUrl }) {
    const BASE_URL = backendUrl || API;

    const [exams, setExams] = useState([]);
    const [attempts, setAttempts] = useState([]);
    const [selectedExam, setSelectedExam] = useState(null);
    const [selectedAttempt, setSelectedAttempt] = useState(null);
    const [result, setResult] = useState(null);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [filter, setFilter] = useState("ALL");

    const isStudent = role === "STUDENT";
    const isAdmin = ["ADMIN", "EXAM_OFFICER"].includes(role);

    const [form, setForm] = useState({
        examName: "",
        subject: "",
        description: "",
        paperId: "",
        startTime: "",
        endTime: "",
        durationMinutes: "60",
        totalQuestions: "10"
    });

    const token = localStorage.getItem("examguard_token");

    const request = useCallback(async (path, options = {}) => {
        const response = await fetch(`${BASE_URL}${path}`, {
            ...options,
            headers: {
                "Content-Type": "application/json",
                Authorization: `Bearer ${token}`,
                ...options.headers
            }
        });

        const text = await response.text();

        let data = text;

        try {
            data = text ? JSON.parse(text) : null;
        } catch {
            // Keep plain text response.
        }

        if (!response.ok) {
            throw new Error(
                typeof data === "string"
                    ? data
                    : data?.message || `Request failed (${response.status})`
            );
        }

        return data;
    }, [BASE_URL, token]);

    const loadExams = useCallback(async () => {
        setLoading(true);
        setError("");

        try {
            const data = await request("/api/exams");
            setExams(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [request]);

    const loadAttempts = useCallback(async (examId = null) => {
        setLoading(true);
        setError("");

        try {
            let path;

            if (isStudent) {
                path = "/api/exam-attempts/my";
            } else {
                if (!examId) {
                    setAttempts([]);
                    return;
                }

                path = `/api/exam-attempts/exam/${examId}`;
            }

            const data = await request(path);
            setAttempts(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [isStudent, request]);

    useEffect(() => {
        loadExams();

        if (isStudent) {
            loadAttempts();
        }
    }, [loadExams, loadAttempts, isStudent]);

    const updateForm = (field, value) => {
        setForm(previous => ({
            ...previous,
            [field]: value
        }));
    };

    const createExam = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError("");
        setMessage("");

        try {
            const payload = {
                examName: form.examName.trim(),
                subject: form.subject.trim(),
                description: form.description.trim(),
                startTime: form.startTime,
                endTime: form.endTime,
                durationMinutes: Number(form.durationMinutes),
                totalQuestions: Number(form.totalQuestions)
            };

            if (form.paperId.trim()) {
                payload.paperId = Number(form.paperId);
            }

            await request("/api/exams", {
                method: "POST",
                body: JSON.stringify(payload)
            });

            setMessage("Examination created successfully.");

            setForm({
                examName: "",
                subject: "",
                description: "",
                paperId: "",
                startTime: "",
                endTime: "",
                durationMinutes: "60",
                totalQuestions: "10"
            });

            await loadExams();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const examAction = async (examId, action) => {
        setLoading(true);
        setError("");
        setMessage("");

        try {
            await request(`/api/exams/${examId}/${action}`, {
                method: "POST"
            });

            setMessage(`Exam ${action} operation completed.`);
            await loadExams();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const startAttempt = async (exam) => {
        setLoading(true);
        setError("");
        setMessage("");
        setSelectedExam(exam);
        setSelectedAttempt(null);
        setResult(null);

        try {
            const data = await request(
                `/api/exam-attempts/start/${exam.id}`,
                { method: "POST" }
            );

            setSelectedAttempt(data);
            setMessage("Exam attempt started successfully.");

            await loadAttempts();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const viewAttempts = async (exam) => {
        setSelectedExam(exam);
        setSelectedAttempt(null);
        setResult(null);
        await loadAttempts(exam.id);
    };

    const openAttempt = async (attemptId) => {
        setLoading(true);
        setError("");
        setResult(null);

        try {
            const data = await request(`/api/exam-attempts/${attemptId}`);
            setSelectedAttempt(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const submitAttempt = async (attemptId) => {
        if (!window.confirm("Are you sure you want to submit this exam?")) {
            return;
        }

        setLoading(true);
        setError("");
        setMessage("");

        try {
            await request(`/api/exam-attempts/${attemptId}/submit`, {
                method: "POST"
            });

            setMessage("Exam submitted successfully.");

            await openAttempt(attemptId);
            await loadAttempts();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const autoSubmitAttempt = async (attemptId) => {
        setLoading(true);
        setError("");
        setMessage("");

        try {
            await request(`/api/exam-attempts/${attemptId}/auto-submit`, {
                method: "POST"
            });

            setMessage("Exam automatically submitted.");
            await openAttempt(attemptId);
            await loadAttempts();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const terminateAttempt = async (attemptId) => {
        if (!window.confirm("Terminate this student's exam attempt?")) {
            return;
        }

        setLoading(true);
        setError("");
        setMessage("");

        try {
            await request(`/api/exam-attempts/${attemptId}/terminate`, {
                method: "POST"
            });

            setMessage("Exam attempt terminated.");
            await openAttempt(attemptId);

            if (selectedExam) {
                await loadAttempts(selectedExam.id);
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const viewResult = async (attemptId) => {
        setLoading(true);
        setError("");
        setResult(null);

        try {
            const data = await request(
                `/api/exam-attempts/${attemptId}/result`
            );

            setResult(data);
            setMessage("Examination result loaded successfully.");
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const visibleExams = exams.filter(exam => {
        return filter === "ALL" || exam.status === filter;
    });

    const inputStyle = {
        width: "100%",
        padding: "11px",
        border: "1px solid #d1d5db",
        borderRadius: "7px",
        boxSizing: "border-box",
        fontSize: "14px"
    };

    const labelStyle = {
        display: "block",
        fontWeight: "600",
        marginBottom: "6px",
        fontSize: "13px"
    };

    const buttonStyle = {
        padding: "9px 14px",
        background: "#1d4ed8",
        color: "white",
        border: "none",
        borderRadius: "7px",
        cursor: "pointer",
        fontWeight: "600"
    };

    const panelStyle = {
        background: "white",
        border: "1px solid #e5e7eb",
        borderRadius: "10px",
        padding: "18px",
        marginTop: "16px"
    };

    const field = (label, value, onChange, type = "text", required = true) => (
        <div style={{ marginBottom: "14px" }}>
            <label style={labelStyle}>{label}</label>
            <input
                type={type}
                value={value}
                onChange={e => onChange(e.target.value)}
                required={required}
                style={inputStyle}
            />
        </div>
    );

    return (
        <div style={{ padding: "20px", color: "#111827" }}>

            <div style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                flexWrap: "wrap",
                gap: "12px"
            }}>
                <div>
                    <h2>Online Examination Management</h2>
                    <p style={{ color: "#6b7280" }}>
                        Examination scheduling, student attempts and results
                    </p>
                </div>

                <button
                    style={buttonStyle}
                    onClick={() => {
                        loadExams();
                        loadAttempts(selectedExam?.id);
                    }}
                    disabled={loading}
                >
                    Refresh
                </button>
            </div>

            {error && (
                <div role="alert" style={{
                    ...panelStyle,
                    color: "#b91c1c",
                    background: "#fef2f2"
                }}>
                    {error}
                </div>
            )}

            {message && (
                <div role="status" style={{
                    ...panelStyle,
                    color: "#166534",
                    background: "#f0fdf4"
                }}>
                    {message}
                </div>
            )}

            {isAdmin && (
                <div style={panelStyle}>
                    <h3>Create New Examination</h3>

                    <form onSubmit={createExam}>
                        {field(
                            "Exam Name",
                            form.examName,
                            v => updateForm("examName", v)
                        )}

                        {field(
                            "Subject",
                            form.subject,
                            v => updateForm("subject", v)
                        )}

                        <div style={{ marginBottom: "14px" }}>
                            <label style={labelStyle}>Description</label>
                            <textarea
                                style={inputStyle}
                                rows="3"
                                value={form.description}
                                onChange={e => updateForm("description", e.target.value)}
                            />
                        </div>

                        {field(
                            "Question Paper ID (optional)",
                            form.paperId,
                            v => updateForm("paperId", v),
                            "number",
                            false
                        )}

                        {field(
                            "Start Time",
                            form.startTime,
                            v => updateForm("startTime", v),
                            "datetime-local"
                        )}

                        {field(
                            "End Time",
                            form.endTime,
                            v => updateForm("endTime", v),
                            "datetime-local"
                        )}

                        {field(
                            "Duration (minutes)",
                            form.durationMinutes,
                            v => updateForm("durationMinutes", v),
                            "number"
                        )}

                        {field(
                            "Total Questions",
                            form.totalQuestions,
                            v => updateForm("totalQuestions", v),
                            "number"
                        )}

                        <button style={buttonStyle} disabled={loading}>
                            Create Examination
                        </button>
                    </form>
                </div>
            )}

            <div style={panelStyle}>
                <h3>Examination Schedule</h3>

                <div style={{ marginBottom: "15px" }}>
                    <label style={labelStyle}>Filter by Status</label>

                    <select
                        style={inputStyle}
                        value={filter}
                        onChange={e => setFilter(e.target.value)}
                    >
                        <option value="ALL">All Examinations</option>
                        <option value="SCHEDULED">Scheduled</option>
                        <option value="LIVE">Live</option>
                        <option value="COMPLETED">Completed</option>
                        <option value="CANCELLED">Cancelled</option>
                    </select>
                </div>

                {loading && <p>Loading examinations...</p>}

                {!loading && visibleExams.length === 0 && (
                    <p>No examinations found.</p>
                )}

                {visibleExams.map(exam => (
                    <div key={exam.id} style={{
                        border: "1px solid #e5e7eb",
                        borderRadius: "8px",
                        padding: "15px",
                        marginBottom: "12px"
                    }}>
                        <div style={{
                            display: "flex",
                            justifyContent: "space-between",
                            flexWrap: "wrap",
                            gap: "10px"
                        }}>
                            <h3 style={{ margin: 0 }}>{exam.examName}</h3>

                            <strong style={{
                                color: exam.status === "LIVE"
                                    ? "#15803d"
                                    : "#475569"
                            }}>
                                {exam.status}
                            </strong>
                        </div>

                        <p>Exam ID: {exam.id}</p>
                        <p>Subject: {exam.subject}</p>
                        <p>Description: {exam.description || "—"}</p>
                        <p>Paper ID: {exam.paperId ?? "Not linked"}</p>
                        <p>Start: {exam.startTime || "—"}</p>
                        <p>End: {exam.endTime || "—"}</p>
                        <p>Duration: {exam.durationMinutes} minutes</p>
                        <p>Total Questions: {exam.totalQuestions}</p>

                        <div style={{
                            display: "flex",
                            flexWrap: "wrap",
                            gap: "8px"
                        }}>
                            {isAdmin && exam.status === "SCHEDULED" && (
                                <button
                                    style={buttonStyle}
                                    onClick={() => examAction(exam.id, "start")}
                                    disabled={loading}
                                >
                                    Start Exam
                                </button>
                            )}

                            {isAdmin && exam.status === "LIVE" && (
                                <button
                                    style={buttonStyle}
                                    onClick={() => examAction(exam.id, "complete")}
                                    disabled={loading}
                                >
                                    Complete Exam
                                </button>
                            )}

                            {isAdmin && !["COMPLETED", "CANCELLED"].includes(exam.status) && (
                                <button
                                    style={{ ...buttonStyle, background: "#b91c1c" }}
                                    onClick={() => examAction(exam.id, "cancel")}
                                    disabled={loading}
                                >
                                    Cancel Exam
                                </button>
                            )}

                            {isStudent && exam.status === "LIVE" && (
                                <button
                                    style={buttonStyle}
                                    onClick={() => startAttempt(exam)}
                                    disabled={loading}
                                >
                                    Start Attempt
                                </button>
                            )}

                            {isAdmin && (
                                <button
                                    style={{ ...buttonStyle, background: "#475569" }}
                                    onClick={() => viewAttempts(exam)}
                                    disabled={loading}
                                >
                                    View Student Attempts
                                </button>
                            )}
                        </div>
                    </div>
                ))}
            </div>

            {selectedAttempt && (
                <div style={panelStyle}>
                    <h3>Exam Attempt Details</h3>

                    <p>Attempt ID: {selectedAttempt.id}</p>
                    <p>Exam ID: {selectedAttempt.examId ?? selectedAttempt.exam?.id ?? "—"}</p>
                    <p>Status: {selectedAttempt.status}</p>
                    <p>Started: {selectedAttempt.startTime || selectedAttempt.startedAt || "—"}</p>
                    <p>Submitted: {selectedAttempt.submittedAt || "—"}</p>

                    {selectedAttempt.status === "IN_PROGRESS" && (
                        <button
                            style={buttonStyle}
                            onClick={() => submitAttempt(selectedAttempt.id)}
                            disabled={loading}
                        >
                            Submit Exam
                        </button>
                    )}

                    {selectedAttempt.status === "IN_PROGRESS" && (
                        <button
                            style={{ ...buttonStyle, marginLeft: "8px" }}
                            onClick={() => autoSubmitAttempt(selectedAttempt.id)}
                            disabled={loading}
                        >
                            Auto Submit
                        </button>
                    )}

                    {selectedAttempt.status !== "IN_PROGRESS" && (
                        <button
                            style={buttonStyle}
                            onClick={() => viewResult(selectedAttempt.id)}
                            disabled={loading}
                        >
                            View Result
                        </button>
                    )}
                </div>
            )}

            {attempts.length > 0 && (
                <div style={panelStyle}>
                    <h3>{isStudent ? "My Exam Attempts" : "Student Exam Attempts"}</h3>

                    {attempts.map(attempt => (
                        <div key={attempt.id} style={{
                            borderBottom: "1px solid #e5e7eb",
                            padding: "12px 0"
                        }}>
                            <strong>Attempt #{attempt.id}</strong>
                            <p>Status: {attempt.status}</p>
                            <p>Started: {attempt.startTime || attempt.startedAt || "—"}</p>

                            <div style={{
                                display: "flex",
                                flexWrap: "wrap",
                                gap: "8px"
                            }}>
                                <button
                                    style={buttonStyle}
                                    onClick={() => openAttempt(attempt.id)}
                                    disabled={loading}
                                >
                                    View Attempt
                                </button>

                                {attempt.status !== "IN_PROGRESS" && (
                                    <button
                                        style={buttonStyle}
                                        onClick={() => viewResult(attempt.id)}
                                        disabled={loading}
                                    >
                                        View Result
                                    </button>
                                )}

                                {isAdmin && attempt.status === "IN_PROGRESS" && (
                                    <button
                                        style={{ ...buttonStyle, background: "#b91c1c" }}
                                        onClick={() => terminateAttempt(attempt.id)}
                                        disabled={loading}
                                    >
                                        Terminate Attempt
                                    </button>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            )}

            {result && (
                <div style={panelStyle}>
                    <h3>Examination Result</h3>

                    <pre style={{
                        whiteSpace: "pre-wrap",
                        overflowWrap: "anywhere",
                        background: "#f3f4f6",
                        padding: "12px",
                        borderRadius: "8px"
                    }}>
                        {JSON.stringify(result, null, 2)}
                    </pre>
                </div>
            )}

            {loading && (
                <p style={{ color: "#6b7280" }}>Processing...</p>
            )}
        </div>
    );
}
