import { useState } from "react";

const MODES = [
  { id: "CASUAL", label: "Zwykła" },
  { id: "RANKED", label: "Rankingowa" },
  { id: "LOCAL", label: "Przy 1 PC" },
];

export default function Lobby({ onEnter }) {
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);

  async function choose(mode) {
    if (pending) {
      return;
    }
    setPending(true);
    setError("");
    try {
      const response = await fetch("/api/lobby", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ mode }),
      });
      if (!response.ok) {
        throw new Error(String(response.status));
      }
      const body = await response.json();
      if (body.location !== "/preparation") {
        throw new Error(body.location ?? "");
      }
      onEnter({ location: body.location, mode: body.mode });
    } catch {
      setError("Brak połączenia z serwerem.");
      setPending(false);
    }
  }

  return (
    <main className="page">
      <div className="lobby">
        {MODES.map((mode) => (
          <button
            key={mode.id}
            type="button"
            className="start"
            onClick={() => choose(mode.id)}
            disabled={pending}
          >
            {mode.label}
          </button>
        ))}
        {error && <p className="error">{error}</p>}
      </div>
    </main>
  );
}
