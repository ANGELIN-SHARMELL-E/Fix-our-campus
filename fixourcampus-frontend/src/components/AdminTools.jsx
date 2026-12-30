import { useState } from "react";
import { api } from "../api";
import DepartmentSelect from "./DepartmentSelect";

export default function AdminTools({
    users,
    departments,
    categories,
    busy,
    runAction
}) {

    const [role, setRole] = useState("STUDENT");

    async function submit(event, action) {

        event.preventDefault();

        const form = event.currentTarget;

        const data = Object.fromEntries(new FormData(form));

        if (data.departmentId) {
            data.departmentId = Number(data.departmentId);
        } else {
            delete data.departmentId;
        }

        const success = await runAction(
            () => action(data),
            "Saved successfully."
        );

        if (success) {
            form.reset();
            setRole("STUDENT");
        }
    }

    return (

        <div className="admin-grid">

            <section className="panel">

                <h2>Departments</h2>

                <form
                    className="form"
                    onSubmit={e => submit(e, api.createDepartment)}
                >

                    <input
                        name="name"
                        placeholder="Department name"
                        required
                    />

                    <button className="primary" disabled={busy}>
                        Add department
                    </button>

                </form>

                <ul className="record-list">

                    {departments.map(d => (
                        <li key={d.id}>{d.name}</li>
                    ))}

                </ul>

            </section>

            <section className="panel">

                <h2>Categories</h2>

                <form
                    className="form"
                    onSubmit={e => submit(e, api.createCategory)}
                >

                    <input
                        name="name"
                        placeholder="Category name"
                        required
                    />

                    <DepartmentSelect departments={departments} />

                    <button className="primary" disabled={busy}>
                        Add category
                    </button>

                </form>

                <ul className="record-list">

                    {categories.map(c => (
                        <li key={c.id}>
                            {c.name} — {c.department?.name}
                        </li>
                    ))}

                </ul>

            </section>

            <section className="panel users-panel">

                <h2>Create user</h2>

                <form
                    className="form"
                    onSubmit={e => submit(e, api.createUser)}
                >

                    <div className="form-grid">

                        <input name="name" placeholder="Name" required />

                        <input
                            name="email"
                            type="email"
                            placeholder="Email"
                            required
                        />

                        <input
                            name="password"
                            type="password"
                            placeholder="Password"
                            minLength={8}
                            maxLength={72}
                            required
                        />

                        <select
                            name="role"
                            value={role}
                            onChange={e => setRole(e.target.value)}
                        >

                            <option value="STUDENT">Student</option>
                            <option value="STAFF">Staff</option>
                            <option value="ADMIN">Admin</option>

                        </select>

                        {role === "STAFF" && (
                            <DepartmentSelect departments={departments} />
                        )}

                    </div>

                    <button className="primary" disabled={busy}>
                        Create user
                    </button>

                </form>

                <h3>Set initial password</h3>

                <form
                    className="form"
                    onSubmit={e => submit(e, data =>
                        api.initialPassword(data.userId, data.password)
                    )}
                >

                    <select name="userId" required>

                        <option value="">Select existing user</option>

                        {users.map(u => (
                            <option key={u.id} value={u.id}>
                                {u.name} — {u.email}
                            </option>
                        ))}

                    </select>

                    <input
                        name="password"
                        type="password"
                        placeholder="Initial password"
                        minLength={8}
                        maxLength={72}
                        required
                    />

                    <button className="primary" disabled={busy}>
                        Set password
                    </button>

                </form>

                <div className="table-wrap">

                    <table>

                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Role</th>
                                <th>Department</th>
                            </tr>
                        </thead>

                        <tbody>

                            {users.map(u => (

                                <tr key={u.id}>

                                    <td>{u.name}</td>
                                    <td>{u.email}</td>
                                    <td>{u.role}</td>
                                    <td>{u.department?.name || "—"}</td>

                                </tr>

                            ))}

                        </tbody>

                    </table>

                </div>

            </section>

        </div>
    );
}