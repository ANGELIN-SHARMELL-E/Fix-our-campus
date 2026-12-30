import { useState } from "react";
import { api, setToken } from "../api";

export default function Auth({ onLogin, expired }) {

    const [register, setRegister] = useState(false);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState("");

    async function submit(event) {

        event.preventDefault();

        const form = event.currentTarget;
        const data = Object.fromEntries(new FormData(form));

        setBusy(true);
        setMessage("");

        try {

            if (register) {

                await api.register(data);
                form.reset();

                setRegister(false);
                setMessage("Registration successful. Please sign in.");

            } else {

                const response = await api.login(data);

                setToken(response.token);
                onLogin(response.user);
            }

        } catch (error) {

            setMessage(error.message);

        } finally {

            setBusy(false);
        }
    }

    return (
        <main className="auth-page">

            <section className="panel auth-panel">

                <h1>FixOurCampus</h1>

                <h2>
                    {register ? "Student Registration" : "Login"}
                </h2>

                {expired && <p>Session expired. Please log in again.</p>}

                {message && <p>{message}</p>}

                <form className="form" onSubmit={submit}
                    key={register ? "register" : "login"}>

                    {register && (
                        <label>
                            Name
                            <input name="name" required />
                        </label>
                    )}

                    <label>
                        Email
                        <input name="email" type="email" required />
                    </label>

                    <label>
                        Password
                        <input
                            name="password"
                            type="password"
                            minLength={register ? 8 : undefined}
                            maxLength={72}
                            required
                        />
                    </label>

                    <button className="primary" disabled={busy}>
                        {register ? "Register" : "Login"}
                    </button>

                </form>

                <button
                    className="secondary"
                    disabled={busy}
                    onClick={() => {
                        setRegister(!register);
                        setMessage("");
                    }}
                >
                    {register
                        ? "Already registered? Login"
                        : "New student? Register"}
                </button>

            </section>

        </main>
    );
}