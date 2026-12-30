let token = null;

export function setToken(value) {
    token = value;
}

async function request(path, options = {}, binary = false) {

    const sentToken = token;
    const headers = new Headers(options.headers || {});

    if (sentToken) {
        headers.set("Authorization", "Bearer " + sentToken);
    }

    const response = await fetch("/api" + path, {
        ...options,
        headers
    });

    if (response.status === 401 && sentToken && sentToken === token) {
        setToken(null);
        window.dispatchEvent(new Event("session-expired"));
    }

    if (response.ok && binary) {
        return response.blob();
    }

    const contentType = response.headers.get("content-type") || "";

    const data = contentType.includes("json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        throw new Error(
            data?.message || `Request failed: ${response.status}`
        );
    }

    return data;
}

function json(method, path, body) {
    return request(path, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });
}

const post = (path, body) => json("POST", path, body);

export const api = {

    login: data => post("/auth/login", data),

    register: data => post("/auth/register", data),

    me: () => request("/auth/me"),

    users: () => request("/users"),

    departments: () => request("/departments"),

    categories: () => request("/categories"),

    complaints: () => request("/complaints"),

    studentComplaints: id =>
        request("/complaints/student/" + id),

    departmentComplaints: id =>
        request("/complaints/department/" + id),

    departmentStats: id =>
        request("/complaints/department/" + id + "/stats"),

    createUser: data => post("/users", data),

    initialPassword: (id, password) =>
        json("PATCH", "/users/" + id + "/initial-password", {
            password
        }),

    createDepartment: data => post("/departments", data),

    createCategory: data => post("/categories", data),

    createComplaint: data => post("/complaints", data),

    updateStatus: (id, status) =>
        request(
            "/complaints/" + id + "/status?status=" + status,
            { method: "PATCH" }
        ),

    uploadImage: (id, file) => {

        const body = new FormData();
        body.append("file", file);

        return request("/complaints/" + id + "/image", {
            method: "POST",
            body
        });
    },

    image: id =>
        request("/complaints/" + id + "/image", {}, true)
};