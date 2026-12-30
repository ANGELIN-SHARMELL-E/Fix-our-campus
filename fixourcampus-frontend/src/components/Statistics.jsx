import { useState, useEffect } from "react";
import { api } from "../api";
import { minutes } from "../utils";
import DepartmentSelect from "./DepartmentSelect";

export default function Statistics({
    role,
    departments,
    staffDepartment,
    revision
}) {

    const [selected, setSelected] = useState("");
    const [stats, setStats] = useState(null);
    const [error, setError] = useState("");

    const departmentId = role === "STAFF"
        ? staffDepartment?.id
        : selected || departments[0]?.id;

    useEffect(() => {

        let active = true;

        setStats(null);
        setError("");

        if (departmentId) {

            api.departmentStats(departmentId)

                .then(data => {
                    if (active) setStats(data);
                })

                .catch(error => {
                    if (active) setError(error.message);
                });
        }

        return () => { active = false; };

    }, [departmentId, revision]);

    return (

        <section className="panel">

            <h2>Department Performance</h2>

            {role === "ADMIN" ? (

                <DepartmentSelect
                    departments={departments}
                    value={departmentId || ""}
                    onChange={e => setSelected(e.target.value)}
                />

            ) : (

                <h3>{staffDepartment?.name}</h3>

            )}

            {error && <p>{error}</p>}

            {stats && (

                <>

                    <div className="stats-metrics">

                        <div>
                            <span>Average response time</span>
                            <strong>
                                {minutes(stats.averageResponseTimeMinutes)}
                            </strong>
                        </div>

                        <div>
                            <span>Average resolution time</span>
                            <strong>
                                {minutes(stats.averageResolutionTimeMinutes)}
                            </strong>
                        </div>

                    </div>

                    <div className="status-breakdown">

                        <p>Total: {stats.totalComplaints}</p>

                        <p>Pending: {stats.pending}</p>

                        <p>In progress: {stats.inProgress}</p>

                        <p>Resolved: {stats.resolved}</p>

                    </div>

                </>

            )}

        </section>
    );
}