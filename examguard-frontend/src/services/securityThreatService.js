const API_BASE_URL =
    "http://localhost:8080/api/security/threat-status";

export async function getSecurityDashboard(token) {

    const response = await fetch(
        `${API_BASE_URL}/dashboard`,
        {
            method: "GET",

            headers: {
                "Content-Type": "application/json",

                Authorization:
                    `Bearer ${token}`
            }
        }
    );

    if (!response.ok) {

        throw new Error(
            `Failed to fetch security dashboard: ${response.status}`
        );
    }

    return await response.json();
}

export async function getAllSecurityThreats(token) {

    const response = await fetch(
        `${API_BASE_URL}/all`,
        {
            method: "GET",

            headers: {
                "Content-Type": "application/json",

                Authorization:
                    `Bearer ${token}`
            }
        }
    );

    if (!response.ok) {

        throw new Error(
            `Failed to fetch security threats: ${response.status}`
        );
    }

    return await response.json();
}