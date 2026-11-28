import { useEffect, useState } from "react";
import {
    getSecurityDashboard,
    getAllSecurityThreats
} from "../../services/securityThreatService";

function SecurityDashboard({ token }) {

    const [dashboard, setDashboard] = useState(null);
    const [threats, setThreats] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {

        loadSecurityData();

    }, []);

    const loadSecurityData = async () => {

        try {

            setLoading(true);
            setError("");

            const dashboardData =
                await getSecurityDashboard(token);

            const threatData =
                await getAllSecurityThreats(token);

            setDashboard(dashboardData);
            setThreats(threatData);

        } catch (error) {

            console.error(
                "Security dashboard error:",
                error
            );

            setError(
                error.message ||
                "Failed to load security data"
            );

        } finally {

            setLoading(false);
        }
    };

    if (loading) {

        return (
            <div>
                Loading security dashboard...
            </div>
        );
    }

    if (error) {

        return (
            <div>
                <h3>Security Dashboard Error</h3>

                <p>{error}</p>

                <button onClick={loadSecurityData}>
                    Retry
                </button>
            </div>
        );
    }

    return (
        <div>

            <h1>Security Dashboard</h1>

            {/* ================================= */}
            {/* SUMMARY CARDS */}
            {/* ================================= */}

            <div
                style={{
                    display: "grid",
                    gridTemplateColumns:
                        "repeat(auto-fit, minmax(180px, 1fr))",
                    gap: "20px",
                    marginBottom: "30px"
                }}
            >

                <div>
                    <h3>Total Threats</h3>

                    <h2>
                        {dashboard?.totalThreats ?? 0}
                    </h2>
                </div>

                <div>
                    <h3>Critical</h3>

                    <h2>
                        {dashboard?.criticalThreats ?? 0}
                    </h2>
                </div>

                <div>
                    <h3>High</h3>

                    <h2>
                        {dashboard?.highThreats ?? 0}
                    </h2>
                </div>

                <div>
                    <h3>Medium</h3>

                    <h2>
                        {dashboard?.mediumThreats ?? 0}
                    </h2>
                </div>

                <div>
                    <h3>Low</h3>

                    <h2>
                        {dashboard?.lowThreats ?? 0}
                    </h2>
                </div>

                <div>
                    <h3>Average Risk Score</h3>

                    <h2>
                        {dashboard?.averageRiskScore
                            ?.toFixed(1) ?? "0.0"}
                    </h2>
                </div>

            </div>

            {/* ================================= */}
            {/* RECENT THREATS */}
            {/* ================================= */}

            <div>

                <h2>Recent Security Threats</h2>

                {threats.length === 0 ? (

                    <p>
                        No security threats detected.
                    </p>

                ) : (

                    <table>

                        <thead>

                        <tr>
                            <th>ID</th>
                            <th>Username</th>
                            <th>Event</th>
                            <th>Severity</th>
                            <th>Risk Score</th>
                            <th>Failed Attempts</th>
                            <th>Detected At</th>
                        </tr>

                        </thead>

                        <tbody>

                        {threats.map((threat) => (

                            <tr key={threat.id}>

                                <td>
                                    {threat.id}
                                </td>

                                <td>
                                    {threat.username}
                                </td>

                                <td>
                                    {threat.eventType}
                                </td>

                                <td>
                                    {threat.severity}
                                </td>

                                <td>
                                    {threat.riskScore}
                                </td>

                                <td>
                                    {threat.failedAttempts}
                                </td>

                                <td>
                                    {threat.detectedAt
                                        ? new Date(
                                            threat.detectedAt
                                        ).toLocaleString()
                                        : "-"}
                                </td>

                            </tr>

                        ))}

                        </tbody>

                    </table>

                )}

            </div>

        </div>
    );
}

export default SecurityDashboard;