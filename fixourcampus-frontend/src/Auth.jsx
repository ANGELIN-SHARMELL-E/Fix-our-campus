import { useState } from "react";
import { api, setToken } from "./api";

export default function Auth({ onLogin, expired }) {

    const [register, setRegister] = useState(false);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState("");
    const [notice, setNotice] = useState("");

    async function submit(event) {

        event.preventDefault();

        const form = event.currentTarget;

        const data = Object.fromEntries(new FormData(form));

        setBusy(true);
        setError("");
        setNotice("");

        try {

            if (register) {

                await api.register(data);

                form.reset();

                setRegister(false);

                setNotice("Registration successful. Please sign in.");

            } else {

                const response = await api.login(data);

                setToken(response.token);

                onLogin(response.user);
            }

        } catch (error) {

            setError(error.message);

        } finally {

            setBusy(false);
        }
    }

    return (

        <main className="auth-page">

            <section className="panel auth-panel">

                <div className="auth-brand">

                    <div className="brand-mark">F</div>

                    <strong>FixOurCampus</strong>

                </div>

                <h1>
                    {register ? "Create student account" : "Welcome back"}
                </h1>

                <p>
                    {register
                        ? "Register to report campus issues."
                        : "Sign in to access your campus dashboard."}
                </p>

                {expired && (
                    <div className="notice error">
                        Your session expired. Sign in again.
                    </div>
                )}

                {error && (
                    <div className="notice error">{error}</div>
                )}

                {notice && (
                    <div className="notice success">{notice}</div>
                )}

                <form
                    className="form"
                    onSubmit={submit}
                    key={register ? "register" : "login"}
                >

                    {register && (

                        <label>
                            Name

                            <input
                                name="name"
                                autoComplete="name"
                                required
                            />

                        </label>

                    )}

                    <label>
                        Email

                        <input
                            name="email"
                            type="email"
                            autoComplete="username"
                            required
                        />

                    </label>

                    <label>
                        Password

                        <input
                            name="password"
                            type="password"
                            autoComplete={
                                register
                                    ? "new-password"
                                    : "current-password"
                            }
                            minLength={register ? 8 : undefined}
                            maxLength={72}
                            required
                        />

                    </label>

                    <button
                        className="primary"
                        disabled={busy}
                    >

                        {busy
                            ? "Please wait..."
                            : register ? "Register" : "Sign in"}

                    </button>

                </form>

                <button
                    className="secondary"
                    disabled={busy}
                    onClick={() => {
                        setRegister(!register);
                        setError("");
                        setNotice("");
                    }}
                >

                    {register
                        ? "Already registered? Sign in"
                        : "New student? Create account"}

                </button>

                <p className="hint">
                    Staff and administrator accounts are provided by
                    the campus administrator.
                </p>

            </section>

        </main>
    );
}