import { useEffect, useState } from "react";
import { setToken } from "./api";
import Auth from "./pages/Auth";
import Dashboard from "./pages/Dashboard";

export default function App() {

    const [user, setUser] = useState(null);
    const [expired, setExpired] = useState(false);

    useEffect(() => {

        function endSession() {
            setToken(null);
            setUser(null);
            setExpired(true);
        }

        window.addEventListener("session-expired", endSession);

        return () =>
            window.removeEventListener("session-expired", endSession);

    }, []);

    function logout() {
        setToken(null);
        setUser(null);
        setExpired(false);
    }

    if (!user) {
        return <Auth
            expired={expired}
            onLogin={u => {
                setExpired(false);
                setUser(u);
            }}
        />;
    }

    return <Dashboard
        key={user.id}
        user={user}
        onLogout={logout}
    />;
}