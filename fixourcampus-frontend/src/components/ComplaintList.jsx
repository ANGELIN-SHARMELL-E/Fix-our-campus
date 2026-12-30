import { useState } from "react";
import Attachment from "./Attachment";
import { statusNames, dateText, minutes } from "../utils";

export default function ComplaintList({
    complaints,
    role,
    busy,
    onStatus,
    onImage
}) {

    const [search, setSearch] = useState("");
    const [filter, setFilter] = useState("ALL");

    const visible = complaints.filter(c => {

        const text = [
            c.title,
            c.description,
            c.location,
            c.department?.name,
            c.category?.name
        ].join(" ").toLowerCase();

        return text.includes(search.toLowerCase())
            && (filter === "ALL" || filter === c.status);

    }).sort((a, b) => b.id - a.id);

    return (

        <section className="panel">

            <h2>Complaints</h2>

            <div className="toolbar">

                <input
                    placeholder="Search complaints..."
                    value={search}
                    onChange={e => setSearch(e.target.value)}
                />

                <select
                    value={filter}
                    onChange={e => setFilter(e.target.value)}
                >

                    <option value="ALL">All statuses</option>

                    {Object.entries(statusNames).map(([key, label]) => (
                        <option key={key} value={key}>{label}</option>
                    ))}

                </select>

            </div>

            {!visible.length && <p>No complaints found.</p>}

            <div className="complaint-grid">

                {visible.map(c => (

                    <article className="complaint" key={c.id}>

                        <div className="complaint-top">

                            <span>ISSUE #{c.id}</span>

                            <span className={"status " + c.status.toLowerCase()}>
                                {statusNames[c.status]}
                            </span>

                        </div>

                        <h3>{c.title}</h3>

                        <p>{c.description}</p>

                        <dl className="details">

                            <div>
                                <dt>Location</dt>
                                <dd>{c.location}</dd>
                            </div>

                            <div>
                                <dt>Category</dt>
                                <dd>{c.category?.name}</dd>
                            </div>

                            <div>
                                <dt>Department</dt>
                                <dd>{c.department?.name}</dd>
                            </div>

                            <div>
                                <dt>Created at</dt>
                                <dd>{dateText(c.createdAt)}</dd>
                            </div>

                            {role !== "STUDENT" && (
                                <div>
                                    <dt>Student</dt>
                                    <dd>{c.student?.name}</dd>
                                </div>
                            )}

                        </dl>

                        <div className="timing">

                            <div>
                                <small>Response time</small>
                                <strong>{minutes(c.responseTimeMinutes)}</strong>
                                <span>{dateText(c.respondedAt)}</span>
                            </div>

                            <div>
                                <small>Resolution time</small>
                                <strong>{minutes(c.resolutionTimeMinutes)}</strong>
                                <span>{dateText(c.resolvedAt)}</span>
                            </div>

                        </div>

                        {c.imageName && (
                            <Attachment
                                id={c.id}
                                title={c.title}
                                key={c.imageName}
                            />
                        )}

                        {role === "STUDENT" && !c.imageName && (

                            <label className="attach-file">

                                Attach image

                                <input
                                    type="file"
                                    accept="image/*"
                                    disabled={busy}
                                    onChange={e => {

                                        const file = e.target.files?.[0];

                                        if (file) onImage(c.id, file);

                                        e.target.value = "";
                                    }}
                                />

                            </label>

                        )}

                        {role === "STAFF" && c.status !== "RESOLVED" && (

                            <button
                                className="primary"
                                disabled={busy}
                                onClick={() => onStatus(
                                    c.id,
                                    c.status === "PENDING"
                                        ? "IN_PROGRESS"
                                        : "RESOLVED"
                                )}
                            >

                                {c.status === "PENDING"
                                    ? "Start work"
                                    : "Mark as resolved"}

                            </button>

                        )}

                    </article>

                ))}

            </div>

        </section>
    );
}