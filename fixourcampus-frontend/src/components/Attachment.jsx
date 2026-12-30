import { useEffect, useState } from "react";
import { api } from "../api";

export default function Attachment({ id, title }) {

    const [url, setUrl] = useState("");
    const [error, setError] = useState("");

    useEffect(() => {

        let active = true;
        let objectUrl;

        setUrl("");
        setError("");

        api.image(id).then(blob => {

            if (!active) return;

            objectUrl = URL.createObjectURL(blob);
            setUrl(objectUrl);

        }).catch(error => {
            if (active) setError(error.message);
        });

        return () => {

            active = false;

            if (objectUrl) {
                URL.revokeObjectURL(objectUrl);
            }
        };

    }, [id]);

    if (error) return <p>{error}</p>;

    if (!url) return <p>Loading image...</p>;

    return (

        <a
            className="image-link"
            href={url}
            target="_blank"
            rel="noreferrer"
        >

            <img src={url} alt={title} />

            <span>Open attachment</span>

        </a>
    );
}