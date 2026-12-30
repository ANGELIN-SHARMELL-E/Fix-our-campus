export default function Metrics({ complaints }) {

    const items = [

        ["Total complaints", complaints.length, "total"],

        ["Pending", complaints.filter(
            c => c.status === "PENDING"
        ).length, "pending"],

        ["In progress", complaints.filter(
            c => c.status === "IN_PROGRESS"
        ).length, "progress"],

        ["Resolved", complaints.filter(
            c => c.status === "RESOLVED"
        ).length, "resolved"]
    ];

    return (

        <div className="metrics">

            {items.map(([label, count, tone]) => (

                <div key={label} className={"metric " + tone}>

                    <span className="metric-label">{label}</span>

                    <strong>{count}</strong>

                </div>

            ))}

        </div>
    );
}