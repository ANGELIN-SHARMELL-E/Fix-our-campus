export const statusNames = {
    PENDING: "Pending",
    IN_PROGRESS: "In progress",
    RESOLVED: "Resolved"
};

export const roleNames = {
    STUDENT: "Student",
    STAFF: "Department staff",
    ADMIN: "Administrator"
};

export function dateText(value) {

    if (!value) return "—";

    return new Date(value).toLocaleString("en-IN");
}

export function minutes(value) {

    if (value == null) return "—";

    const total = Math.round(Number(value));

    const days = Math.floor(total / 1440);
    const hours = Math.floor((total % 1440) / 60);
    const mins = total % 60;

    if (days > 0) {
        return `${days}d ${hours}h ${mins}m`;
    }

    if (hours > 0) {
        return `${hours}h ${mins}m`;
    }

    return `${mins}m`;
}