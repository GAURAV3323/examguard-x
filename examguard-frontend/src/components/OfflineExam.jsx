
import { useCallback, useEffect, useState } from "react";

const API = "http://localhost:8080";

export default function OfflineExam() {
    const [activeTab, setActiveTab] = useState("printing");
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const [printRecords, setPrintRecords] = useState([]);
    const [watermarks, setWatermarks] = useState([]);
    const [custodyEvents, setCustodyEvents] = useState([]);
    const [verification, setVerification] = useState(null);

    const [printForm, setPrintForm] = useState({
        examId: "",
        authorizedBy: "",
        authorizedPerson: "",
        copies: "1",
        distributionLocation: ""
    });

    const [offlineForm, setOfflineForm] = useState({
        paperId: "",
        recipientName: "",
        recipientEmail: "",
        examCenter: "",
        roomNumber: "",
        issuedBy: ""
    });

    const [custodyForm, setCustodyForm] = useState({
        watermarkRecordId: "",
        eventType: "PRINTED",
        performedBy: "",
        location: "",
        remarks: ""
    });

    const [verifyCode, setVerifyCode] = useState("");

    const token = localStorage.getItem("examguard_token");

    const request = useCallback(async (path, options = {}) => {
        const response = await fetch(`${API}${path}`, {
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
            // Keep plain-text response.
        }

        if (!response.ok) {
            throw new Error(
                typeof data === "string"
                    ? data
                    : data?.message || `Request failed (${response.status})`
            );
        }

        return data;
    }, [token]);

    const refreshData = useCallback(async () => {
        setLoading(true);
        setError("");

        try {
            const [prints, events] = await Promise.all([
                request("/api/print-records"),
                request("/api/custody")
            ]);

            setPrintRecords(Array.isArray(prints) ? prints : []);
            setCustodyEvents(Array.isArray(events) ? events : []);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }, [request]);

    useEffect(() => {
        refreshData();
    }, [refreshData]);

    const updateField = (setter, form, field, value) => {
        setter({ ...form, [field]: value });
    };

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
        padding: "10px 15px",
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

    const renderInput = (
        label,
        value,
        onChange,
        type = "text",
        required = true
    ) => (
        <div style={{ marginBottom: "14px" }}>
            <label style={labelStyle}>{label}</label>
            <input
                style={inputStyle}
                type={type}
                value={value}
                onChange={(e) => onChange(e.target.value)}
                required={required}
            />
        </div>
    );

    const handlePrintAuthorization = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError("");
        setMessage("");

        try {
            await request(
                `/api/print-records/authorize/${Number(printForm.examId)}`,
                {
                    method: "POST",
                    body: JSON.stringify({
                        authorizedBy: Number(printForm.authorizedBy),
                        authorizedPerson: printForm.authorizedPerson,
                        copies: Number(printForm.copies),
                        distributionLocation: printForm.distributionLocation
                    })
                }
            );

            setMessage("Print authorization created successfully.");

            setPrintForm({
                examId: "",
                authorizedBy: "",
                authorizedPerson: "",
                copies: "1",
                distributionLocation: ""
            });

            await refreshData();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const updatePrintStatus = async (id, status) => {
        setLoading(true);
        setError("");
        setMessage("");

        try {
            await request(
                `/api/print-records/${id}/status?status=${encodeURIComponent(status)}`,
                { method: "PATCH" }
            );

            setMessage(`Print record updated to ${status}.`);
            await refreshData();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const generatePrintWatermark = async (id) => {
        setLoading(true);
        setError("");
        setMessage("");

        try {
            const result = await request(
                `/api/watermarks/generate/${id}`,
                { method: "POST" }
            );

            setMessage("Print-linked watermark generated successfully.");
            setWatermarks(Array.isArray(result) ? result : [result]);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const loadPrintWatermarks = async (id) => {
        setLoading(true);
        setError("");

        try {
            const result = await request(
                `/api/watermarks/print-record/${id}`
            );

            setWatermarks(Array.isArray(result) ? result : [result]);
            setMessage("Watermark records loaded.");
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const createOfflineWatermark = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError("");
        setMessage("");

        try {
            const params = new URLSearchParams();

            params.set("paperId", offlineForm.paperId);
            params.set("recipientName", offlineForm.recipientName);
            params.set("issuedBy", offlineForm.issuedBy);

            if (offlineForm.recipientEmail) {
                params.set("recipientEmail", offlineForm.recipientEmail);
            }

            if (offlineForm.examCenter) {
                params.set("examCenter", offlineForm.examCenter);
            }

            if (offlineForm.roomNumber) {
                params.set("roomNumber", offlineForm.roomNumber);
            }

            await request(
                `/api/offline-watermarks/create?${params.toString()}`,
                { method: "POST" }
            );

            setMessage("Offline watermark record created successfully.");

            setOfflineForm({
                paperId: "",
                recipientName: "",
                recipientEmail: "",
                examCenter: "",
                roomNumber: "",
                issuedBy: ""
            });
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const createCustodyEvent = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError("");
        setMessage("");

        try {
            await request("/api/custody", {
                method: "POST",
                body: JSON.stringify({
                    watermarkRecordId: Number(custodyForm.watermarkRecordId),
                    eventType: custodyForm.eventType,
                    performedBy: custodyForm.performedBy,
                    location: custodyForm.location,
                    remarks: custodyForm.remarks
                })
            });

            setMessage("Custody event recorded successfully.");
            await refreshData();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const verifyWatermark = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError("");
        setVerification(null);

        try {
            const result = await request(
                `/api/watermarks/verify/${encodeURIComponent(verifyCode)}`
            );

            setVerification(result);
            setMessage("Watermark verification completed.");
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const verifyCustody = async (id) => {
        setLoading(true);
        setError("");
        setVerification(null);

        try {
            const result = await request(`/api/custody/report/${id}`);
            setVerification(result);
            setMessage("Custody integrity report loaded.");
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    const tabs = [
        ["printing", "Print Authorization"],
        ["watermarks", "Watermark Generation"],
        ["distribution", "Distribution"],
        ["custody", "Chain of Custody"],
        ["verification", "Verification"]
    ];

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
                    <h2>Offline Exam Management</h2>
                    <p style={{ color: "#6b7280" }}>
                        Secure printing, forensic watermarking and custody tracking
                    </p>
                </div>

                <button
                    style={buttonStyle}
                    onClick={refreshData}
                    disabled={loading}
                >
                    Refresh Records
                </button>
            </div>

            <div style={{
                display: "flex",
                flexWrap: "wrap",
                gap: "8px",
                marginTop: "20px"
            }}>
                {tabs.map(([key, label]) => (
                    <button
                        key={key}
                        style={{
                            ...buttonStyle,
                            background: activeTab === key ? "#1d4ed8" : "#e5e7eb",
                            color: activeTab === key ? "white" : "#111827"
                        }}
                        onClick={() => {
                            setActiveTab(key);
                            setMessage("");
                            setError("");
                        }}
                    >
                        {label}
                    </button>
                ))}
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

            {activeTab === "printing" && (
                <>
                    <div style={panelStyle}>
                        <h3>Authorize Examination Printing</h3>

                        <form onSubmit={handlePrintAuthorization}>
                            {renderInput(
                                "Online Exam ID",
                                printForm.examId,
                                v => updateField(setPrintForm, printForm, "examId", v),
                                "number"
                            )}

                            {renderInput(
                                "Authorized By (User ID)",
                                printForm.authorizedBy,
                                v => updateField(setPrintForm, printForm, "authorizedBy", v),
                                "number"
                            )}

                            {renderInput(
                                "Authorized Person",
                                printForm.authorizedPerson,
                                v => updateField(setPrintForm, printForm, "authorizedPerson", v)
                            )}

                            {renderInput(
                                "Number of Copies",
                                printForm.copies,
                                v => updateField(setPrintForm, printForm, "copies", v),
                                "number"
                            )}

                            {renderInput(
                                "Distribution Location",
                                printForm.distributionLocation,
                                v => updateField(setPrintForm, printForm, "distributionLocation", v)
                            )}

                            <button style={buttonStyle} disabled={loading}>
                                Authorize Printing
                            </button>
                        </form>
                    </div>

                    <div style={panelStyle}>
                        <h3>Print Authorization Records</h3>

                        {printRecords.length === 0 ? (
                            <p>No print records found.</p>
                        ) : (
                            printRecords.map(record => (
                                <div key={record.id} style={{
                                    padding: "12px 0",
                                    borderBottom: "1px solid #e5e7eb"
                                }}>
                                    <strong>Print Record #{record.id}</strong>
                                    <p>Exam ID: {record.exam?.id ?? "—"}</p>
                                    <p>Authorized Person: {record.authorizedPerson}</p>
                                    <p>Copies: {record.copies}</p>
                                    <p>Location: {record.distributionLocation}</p>
                                    <p>Status: {record.status}</p>

                                    <div style={{
                                        display: "flex",
                                        flexWrap: "wrap",
                                        gap: "8px"
                                    }}>
                                        {record.status === "AUTHORIZED" && (
                                            <button
                                                style={buttonStyle}
                                                onClick={() => updatePrintStatus(record.id, "PRINTED")}
                                                disabled={loading}
                                            >
                                                Mark Printed
                                            </button>
                                        )}

                                        {record.status === "PRINTED" && (
                                            <button
                                                style={buttonStyle}
                                                onClick={() => updatePrintStatus(record.id, "DISTRIBUTED")}
                                                disabled={loading}
                                            >
                                                Mark Distributed
                                            </button>
                                        )}

                                        {["AUTHORIZED", "PRINTED"].includes(record.status) && (
                                            <button
                                                style={buttonStyle}
                                                onClick={() => generatePrintWatermark(record.id)}
                                                disabled={loading}
                                            >
                                                Generate Watermark
                                            </button>
                                        )}

                                        <button
                                            style={buttonStyle}
                                            onClick={() => loadPrintWatermarks(record.id)}
                                            disabled={loading}
                                        >
                                            View Watermarks
                                        </button>
                                    </div>
                                </div>
                            ))
                        )}
                    </div>

                    {watermarks.length > 0 && (
                        <div style={panelStyle}>
                            <h3>Print-Linked Watermarks</h3>
                            {watermarks.map((item, index) => (
                                <pre key={item.id ?? index} style={{
                                    whiteSpace: "pre-wrap",
                                    overflowWrap: "anywhere"
                                }}>
                                    {JSON.stringify(item, null, 2)}
                                </pre>
                            ))}
                        </div>
                    )}
                </>
            )}

            {activeTab === "watermarks" && (
                <div style={panelStyle}>
                    <h3>Create Offline Custody Watermark</h3>

                    <form onSubmit={createOfflineWatermark}>
                        {renderInput(
                            "Question Paper ID",
                            offlineForm.paperId,
                            v => updateField(setOfflineForm, offlineForm, "paperId", v),
                            "number"
                        )}

                        {renderInput(
                            "Recipient Name",
                            offlineForm.recipientName,
                            v => updateField(setOfflineForm, offlineForm, "recipientName", v)
                        )}

                        {renderInput(
                            "Recipient Email",
                            offlineForm.recipientEmail,
                            v => updateField(setOfflineForm, offlineForm, "recipientEmail", v),
                            "email",
                            false
                        )}

                        {renderInput(
                            "Exam Center",
                            offlineForm.examCenter,
                            v => updateField(setOfflineForm, offlineForm, "examCenter", v),
                            "text",
                            false
                        )}

                        {renderInput(
                            "Room Number",
                            offlineForm.roomNumber,
                            v => updateField(setOfflineForm, offlineForm, "roomNumber", v),
                            "text",
                            false
                        )}

                        {renderInput(
                            "Issued By (User ID)",
                            offlineForm.issuedBy,
                            v => updateField(setOfflineForm, offlineForm, "issuedBy", v),
                            "number"
                        )}

                        <button style={buttonStyle} disabled={loading}>
                            Create Offline Watermark
                        </button>
                    </form>
                </div>
            )}

            {activeTab === "distribution" && (
                <div style={panelStyle}>
                    <h3>Distribution Management</h3>

                    {printRecords.length === 0 ? (
                        <p>No print records available.</p>
                    ) : (
                        printRecords.map(record => (
                            <div key={record.id} style={{
                                padding: "12px 0",
                                borderBottom: "1px solid #e5e7eb"
                            }}>
                                <strong>Print Record #{record.id}</strong>
                                <p>Recipient: {record.authorizedPerson}</p>
                                <p>Location: {record.distributionLocation}</p>
                                <p>Status: {record.status}</p>

                                {record.status === "PRINTED" && (
                                    <button
                                        style={buttonStyle}
                                        onClick={() => updatePrintStatus(record.id, "DISTRIBUTED")}
                                        disabled={loading}
                                    >
                                        Confirm Distribution
                                    </button>
                                )}
                            </div>
                        ))
                    )}
                </div>
            )}

            {activeTab === "custody" && (
                <>
                    <div style={panelStyle}>
                        <h3>Record Chain-of-Custody Event</h3>

                        <p style={{ color: "#6b7280", fontSize: "13px" }}>
                            Events must follow the backend lifecycle:
                            PRINTED → DISPATCHED → RECEIVED → DISTRIBUTED → COLLECTED → SEALED.
                        </p>

                        <form onSubmit={createCustodyEvent}>
                            {renderInput(
                                "Offline Watermark Record ID",
                                custodyForm.watermarkRecordId,
                                v => updateField(setCustodyForm, custodyForm, "watermarkRecordId", v),
                                "number"
                            )}

                            <div style={{ marginBottom: "14px" }}>
                                <label style={labelStyle}>Event Type</label>
                                <select
                                    style={inputStyle}
                                    value={custodyForm.eventType}
                                    onChange={e => updateField(
                                        setCustodyForm,
                                        custodyForm,
                                        "eventType",
                                        e.target.value
                                    )}
                                >
                                    {[
                                        "PRINTED",
                                        "DISPATCHED",
                                        "RECEIVED",
                                        "DISTRIBUTED",
                                        "COLLECTED",
                                        "SEALED"
                                    ].map(type => (
                                        <option key={type} value={type}>
                                            {type}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            {renderInput(
                                "Performed By",
                                custodyForm.performedBy,
                                v => updateField(setCustodyForm, custodyForm, "performedBy", v)
                            )}

                            {renderInput(
                                "Location",
                                custodyForm.location,
                                v => updateField(setCustodyForm, custodyForm, "location", v)
                            )}

                            {renderInput(
                                "Remarks",
                                custodyForm.remarks,
                                v => updateField(setCustodyForm, custodyForm, "remarks", v),
                                "text",
                                false
                            )}

                            <button style={buttonStyle} disabled={loading}>
                                Record Custody Event
                            </button>
                        </form>
                    </div>

                    <div style={panelStyle}>
                        <h3>Custody Event History</h3>

                        {custodyEvents.length === 0 ? (
                            <p>No custody events found.</p>
                        ) : (
                            custodyEvents.map(event => (
                                <div key={event.id} style={{
                                    padding: "12px 0",
                                    borderBottom: "1px solid #e5e7eb"
                                }}>
                                    <strong>{event.eventType}</strong>
                                    <p>Event ID: {event.id}</p>
                                    <p>Watermark Record: {event.watermarkRecordId}</p>
                                    <p>Performed By: {event.performedBy}</p>
                                    <p>Location: {event.location}</p>
                                    <p>Time: {event.eventTime}</p>
                                    <p>Integrity Hash: {event.eventHash || "—"}</p>

                                    <button
                                        style={buttonStyle}
                                        onClick={() => verifyCustody(event.watermarkRecordId)}
                                        disabled={loading}
                                    >
                                        View Integrity Report
                                    </button>
                                </div>
                            ))
                        )}
                    </div>
                </>
            )}

            {activeTab === "verification" && (
                <div style={panelStyle}>
                    <h3>Watermark Verification</h3>

                    <form onSubmit={verifyWatermark}>
                        {renderInput(
                            "Watermark Code",
                            verifyCode,
                            setVerifyCode
                        )}

                        <button style={buttonStyle} disabled={loading}>
                            Verify Watermark
                        </button>
                    </form>
                </div>
            )}

            {verification && (
                <div style={panelStyle}>
                    <h3>Verification / Integrity Report</h3>
                    <pre style={{
                        whiteSpace: "pre-wrap",
                        overflowWrap: "anywhere"
                    }}>
                        {JSON.stringify(verification, null, 2)}
                    </pre>
                </div>
            )}

            {loading && (
                <p style={{ color: "#6b7280", marginTop: "15px" }}>
                    Processing request...
                </p>
            )}
        </div>
    );
}
