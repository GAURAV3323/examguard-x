import { useEffect, useState } from "react";

function PaperManagement() {
    const [papers, setPapers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        fetch("http://localhost:8080/api/papers")
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`Server returned ${response.status}`);
                }

                return response.json();
            })
            .then((data) => {
                setPapers(data);
                setLoading(false);
            })
            .catch((error) => {
                console.error("Failed to load papers:", error);
                setError("Unable to connect to backend");
                setLoading(false);
            });
    }, []);

    const getStatusClass = (status) => {
        switch (status) {
            case "RELEASED":
                return "status-released";

            case "APPROVED":
                return "status-approved";

            case "PENDING_APPROVAL":
                return "status-pending";

            case "DRAFT":
                return "status-draft";

            default:
                return "status-draft";
        }
    };

    return (
        <div className="paper-management">

            {/* HEADER */}
            <div className="page-header">
                <div>
                    <h1>Paper Management</h1>

                    <p>
                        Manage and monitor examination question papers.
                    </p>
                </div>

                <button className="primary-button">
                    + Upload Question Paper
                </button>
            </div>


            {/* STATISTICS */}
            <div className="paper-stats">

                <div className="paper-stat">
                    <span>Total Papers</span>

                    <strong>
                        {papers.length}
                    </strong>
                </div>


                <div className="paper-stat">
                    <span>Released</span>

                    <strong>
                        {
                            papers.filter(
                                (paper) => paper.status === "RELEASED"
                            ).length
                        }
                    </strong>
                </div>


                <div className="paper-stat">
                    <span>Draft</span>

                    <strong>
                        {
                            papers.filter(
                                (paper) => paper.status === "DRAFT"
                            ).length
                        }
                    </strong>
                </div>


                <div className="paper-stat">
                    <span>Pending Approval</span>

                    <strong>
                        {
                            papers.filter(
                                (paper) =>
                                    paper.status === "PENDING_APPROVAL"
                            ).length
                        }
                    </strong>
                </div>

            </div>


            {/* PAPER TABLE */}
            <div className="paper-panel">

                <div className="panel-header">

                    <div>
                        <h3>Question Papers</h3>

                        <p>
                            Papers registered in ExamGuard-X.
                        </p>
                    </div>

                </div>


                {/* LOADING */}
                {loading && (
                    <div className="paper-empty">

                        <h3>Loading papers...</h3>

                        <p>
                            Fetching question papers from Spring Boot.
                        </p>

                    </div>
                )}


                {/* ERROR */}
                {!loading && error && (
                    <div className="paper-empty">

                        <h3>Backend Connection Failed</h3>

                        <p>{error}</p>

                    </div>
                )}


                {/* EMPTY */}
                {!loading &&
                    !error &&
                    papers.length === 0 && (
                        <div className="paper-empty">

                            <div className="empty-icon">
                                📄
                            </div>

                            <h3>No Question Papers</h3>

                            <p>
                                No papers are currently registered.
                            </p>

                        </div>
                    )}


                {/* TABLE */}
                {!loading &&
                    !error &&
                    papers.length > 0 && (

                        <div className="paper-table">

                            {/* TABLE HEADER */}

                            <div className="table-header">

                                <span>Paper</span>

                                <span>Subject</span>

                                <span>Exam</span>

                                <span>Status</span>

                                <span>Created</span>

                            </div>


                            {/* TABLE ROWS */}

                            {papers.map((paper) => (

                                <div
                                    className="table-row"
                                    key={paper.id}
                                >

                                    <div>
                                        <strong>
                                            {paper.title}
                                        </strong>

                                        <small>
                                            Paper ID: #{paper.id}
                                        </small>
                                    </div>


                                    <span>
                    {paper.subject}
                  </span>


                                    <span>
                    {paper.examName}
                  </span>


                                    <span
                                        className={`status-badge ${getStatusClass(
                                            paper.status
                                        )}`}
                                    >
                    {paper.status}
                  </span>


                                    <span>
                    {new Date(
                        paper.createdAt
                    ).toLocaleDateString("en-IN")}
                  </span>

                                </div>

                            ))}

                        </div>

                    )}

            </div>

        </div>
    );
}

export default PaperManagement;