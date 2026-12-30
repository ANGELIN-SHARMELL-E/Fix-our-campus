export default function DepartmentSelect({
    departments,
    value,
    onChange
}) {

    return (
        <select
            name="departmentId"
            value={value}
            onChange={onChange}
            required
        >

            <option value="">Select department</option>

            {departments.map(department => (
                <option key={department.id} value={department.id}>
                    {department.name}
                </option>
            ))}

        </select>
    );
}