import { useEffect, useState } from "react";
import { api } from "../api";
import { roleNames } from "../utils";

import Metrics from "../components/Metrics";
import ComplaintForm from "../components/ComplaintForm";
import ComplaintList from "../components/ComplaintList";
import Statistics from "../components/Statistics";
import AdminTools from "../components/AdminTools";

export default function Dashboard({ user, onLogout }) {

    const role = user.role;
    const staffDeptId = user.department?.id;

    const [view, setView] = useState("overview");
    const [users, setUsers] = useState([]);
    const [departments, setDepartments] = useState([]);
    const [categories, setCategories] = useState([]);
    const [complaints, setComplaints] = useState([]);
    const [revision, setRevision] = useState(0);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState("");

    function refresh() {
        setRevision(value => value + 1);
    }

    useEffect(() => {

        let active = true;

        Promise.all([

            role === "ADMIN" ? api.users() : Promise.resolve([]),

            api.departments(),

            api.categories()

        ]).then(([u, d, c]) => {

            if (!active) return;

            setUsers(u);
            setDepartments(d);
            setCategories(c);

        }).catch(error => {
            if (active) setMessage(error.message);
        });

        return () => { active = false; };

    }, [role, revision]);

    useEffect(() => {

        let active = true;

        if (role === "STAFF" && !staffDeptId) {
            setMessage("No department assigned.");
            return;
        }

        const request = role === "STUDENT"
            ? api.studentComplaints(user.id)
            : role === "STAFF"
                ? api.departmentComplaints(staffDeptId)
                : api.complaints();

        request.then(data => {
            if (active) setComplaints(data);
        }).catch(error => {
            if (active) setMessage(error.message);
        });

        return () => { active = false; };

    }, [user.id, role, staffDeptId, revision]);

    async function runAction(action, successMessage) {

        setBusy(true);

        try {

            await action();
            setMessage(successMessage);
            refresh();

            return true;

        } catch (error) {

            setMessage(error.message);
            return false;

        } finally {
            setBusy(false);
        }
    }

    async function createComplaint(data, file) {

        if (file && file.size > 5 * 1024 * 1024) {
            setMessage("Image must be smaller than 5 MB.");
            return false;
        }

        setBusy(true);

        try {

            const complaint = await api.createComplaint(data);

            let result = "Complaint submitted successfully.";

            if (file) {
                try {
                    await api.uploadImage(complaint.id, file);
                } catch {
                    result = "Complaint saved, but image upload failed.";
                }
            }

            setMessage(result);
            refresh();
            setView("complaints");

            return true;

        } catch (error) {
            setMessage(error.message);
            return false;
        } finally {
            setBusy(false);
        }
    }

    function attachImage(id, file) {

        if (file.size > 5 * 1024 * 1024) {
            setMessage("Image must be smaller than 5 MB.");
            return;
        }

        return runAction(
            () => api.uploadImage(id, file),
            "Image uploaded."
        );
    }

    const navigation = [

        ["overview", "Overview"],

        ["complaints", "Complaints"],

        ...(role === "STUDENT"
            ? [["report", "Report an issue"]]
            : []),

        ...(role === "STAFF" || role === "ADMIN"
            ? [["stats", "Department statistics"]]
            : []),

        ...(role === "ADMIN"
            ? [["manage", "Manage campus"]]
            : [])
    ];

    return (

        <div className="app-shell">

            <aside className="sidebar">

                <div className="brand">
                    <div className="brand-mark">F</div>
                    <strong>FixOurCampus</strong>
                </div>

                <nav>
                    {navigation.map(([key, label]) => (
                        <button
                            key={key}
                            className={
                                view === key
                                    ? "nav-link active"
                                    : "nav-link"
                            }
                            onClick={() => setView(key)}
                        >
                            {label}
                        </button>
                    ))}
                </nav>

                <div className="account-box">

                    <strong>{user.name}</strong>

                    <small>{roleNames[role]}</small>

                    <button
                        className="secondary"
                        disabled={busy}
                        onClick={onLogout}
                    >
                        Logout
                    </button>

                </div>

            </aside>

            <main className="content">

                <header className="topbar">
                    FixOurCampus
                    <button className="secondary" onClick={refresh}>
                        Refresh
                    </button>
                </header>

                <div className="workspace">

                    <h1>Welcome, {user.name}</h1>

                    {message && <div className="notice">{message}</div>}

                    {view === "overview" && (
                        <Metrics complaints={complaints} />
                    )}

                    {(view === "overview" || view === "complaints") && (
                        <ComplaintList
                            complaints={complaints}
                            role={role}
                            busy={busy}
                            onImage={attachImage}
                            onStatus={(id, status) => runAction(
                                () => api.updateStatus(id, status),
                                "Status updated."
                            )}
                        />
                    )}

                    {view === "report" && role === "STUDENT" && (
                        <ComplaintForm
                            user={user}
                            categories={categories}
                            busy={busy}
                            onCreate={createComplaint}
                        />
                    )}

                    {view === "stats" && role !== "STUDENT" && (
                        <Statistics
                            role={role}
                            departments={departments}
                            staffDepartment={user.department}
                            revision={revision}
                        />
                    )}

                    {view === "manage" && role === "ADMIN" && (
                        <AdminTools
                            users={users}
                            departments={departments}
                            categories={categories}
                            busy={busy}
                            runAction={runAction}
                        />
                    )}

                </div>
            </main>
        </div>
    );
}