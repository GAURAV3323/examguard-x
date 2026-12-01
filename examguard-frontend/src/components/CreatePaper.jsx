import { useState } from "react";

const BACKEND_URL = "http://localhost:8080";

function CreatePaper({ onCreated }) {
    const [title, setTitle] = useState("");
    const [subject, setSubject] = useState("");
    const [examName, setExamName] = useState("");
    const [content, setContent] = useState("");

    const [message, setMessage] = useState("");
    const [loading, setLoading] = useState(false);

    const createPaper = async (e) => {
        e.preventDefault();

        if (!title || !subject || !examName || !content) {
            setMessage("Please fill all fields.");
            return;
        }

        setLoading(true);
        setMessage("");

        try {
            const token =
                localStorage.getItem("examguard_token");

            const response = await fetch(
                BACKEND_URL + "/api/papers",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: "Bearer " + token
                    },
                    body: JSON.stringify({
                        title,
                        subject,
                        examName,
                        encryptedContent: content
                    })
                }
            );

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    "Failed to create question paper."
                );
            }

            setMessage(
                "Question paper created successfully."
            );

            setTitle("");
            setSubject("");
            setExamName("");
            setContent("");

            if (onCreated) {
                onCreated(data);
            }

        } catch (error) {
            console.error(
                "Create paper error:",
                error
            );

            setMessage(
                error.message ||
                "Failed to create question paper."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div
            style={{
                background: "white",
                padding: "25px",
                borderRadius: "12px",
                boxShadow:
                    "0 2px 8px rgba(0,0,0,0.08)"
            }}
        >
            <h2>Create Question Paper</h2>

            <form onSubmit={createPaper}>

                <div style={{ marginBottom: "15px" }}>
                    <label>Title</label>

                    <input
                        type="text"
                        value={title}
                        onChange={(e) =>
                            setTitle(e.target.value)
                        }
                        placeholder="Question paper title"
                        style={{
                            width: "100%",
                            padding: "11px",
                            marginTop: "6px",
                            boxSizing: "border-box",
                            border:
                                "1px solid #d1d5db",
                            borderRadius: "7px"
                        }}
                    />
                </div>

                <div style={{ marginBottom: "15px" }}>
                    <label>Subject</label>

                    <input
                        type="text"
                        value={subject}
                        onChange={(e) =>
                            setSubject(e.target.value)
                        }
                        placeholder="Subject"
                        style={{
                            width: "100%",
                            padding: "11px",
                            marginTop: "6px",
                            boxSizing: "border-box",
                            border:
                                "1px solid #d1d5db",
                            borderRadius: "7px"
                        }}
                    />
                </div>

                <div style={{ marginBottom: "15px" }}>
                    <label>Exam Name</label>

                    <input
                        type="text"
                        value={examName}
                        onChange={(e) =>
                            setExamName(e.target.value)
                        }
                        placeholder="Exam name"
                        style={{
                            width: "100%",
                            padding: "11px",
                            marginTop: "6px",
                            boxSizing: "border-box",
                            border:
                                "1px solid #d1d5db",
                            borderRadius: "7px"
                        }}
                    />
                </div>

                <div style={{ marginBottom: "15px" }}>
                    <label>Question Paper Content</label>

                    <textarea
                        value={content}
                        onChange={(e) =>
                            setContent(e.target.value)
                        }
                        placeholder="Enter question paper content..."
                        rows={10}
                        style={{
                            width: "100%",
                            padding: "11px",
                            marginTop: "6px",
                            boxSizing: "border-box",
                            border:
                                "1px solid #d1d5db",
                            borderRadius: "7px",
                            resize: "vertical"
                        }}
                    />
                </div>

                <button
                    type="submit"
                    disabled={loading}
                    style={{
                        padding: "12px 20px",
                        background: "#111827",
                        color: "white",
                        border: "none",
                        borderRadius: "7px",
                        cursor: "pointer"
                    }}
                >
                    {loading
                        ? "Creating..."
                        : "Create Question Paper"}
                </button>

            </form>

            {message && (
                <p
                    style={{
                        marginTop: "20px",
                        color:
                            message.includes(
                                "successfully"
                            )
                                ? "green"
                                : "#dc2626"
                    }}
                >
                    {message}
                </p>
            )}
        </div>
    );
}

export default CreatePaper;