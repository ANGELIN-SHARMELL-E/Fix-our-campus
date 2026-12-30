import { useState } from "react";

export default function ComplaintForm({
    user,
    categories,
    busy,
    onCreate
}) {

    const [categoryId, setCategoryId] = useState("");

    const selected = categories.find(
        c => String(c.id) === categoryId
    );

    async function submit(event) {

        event.preventDefault();

        const form = event.currentTarget;
        const data = new FormData(form);
        const file = data.get("image");

        const success = await onCreate({

            title: data.get("title"),
            description: data.get("description"),
            location: data.get("location"),
            studentId: user.id,
            categoryId: Number(categoryId)

        }, file?.size ? file : null);

        if (success) {
            form.reset();
            setCategoryId("");
        }
    }

    return (

        <section className="panel">

            <h2>Report a campus issue</h2>

            <form className="form" onSubmit={submit}>

                <label>
                    Title
                    <input name="title" required />
                </label>

                <label>
                    Description
                    <textarea name="description" rows={4} required />
                </label>

                <label>
                    Location
                    <input name="location" required />
                </label>

                <label>
                    Category

                    <select
                        value={categoryId}
                        onChange={e => setCategoryId(e.target.value)}
                        required
                    >

                        <option value="">Select category</option>

                        {categories.map(c => (
                            <option key={c.id} value={c.id}>
                                {c.name}
                            </option>
                        ))}

                    </select>

                </label>

                {selected && (

                    <div className="assignment">
                        Assigned Department: {selected.department?.name}
                    </div>

                )}

                <label>
                    Image
                    <input name="image" type="file" accept="image/*" />
                </label>

                <button
                    className="primary"
                    disabled={busy || !categories.length}
                >
                    Submit complaint
                </button>

            </form>

        </section>
    );
}