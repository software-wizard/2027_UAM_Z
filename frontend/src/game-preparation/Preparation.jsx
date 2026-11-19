import { useState } from "react";

const TITLES = {
  CASUAL: "Zwykła",
  RANKED: "Rankingowa",
  LOCAL: "Przy 1 PC",
};

export default function Preparation({ mode, onStart }) {
  const [white, setWhite] = useState("gracz1");
  const [black, setBlack] = useState("gracz2");
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);

  async function play(event) {
    event.preventDefault();
    if (pending) {
      return;
    }
    setPending(true);
    setError("");
    try {
      const response = await fetch("/api/preparation", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ white, black }),
      });
      if (!response.ok) {
        throw new Error(String(response.status));
      }
      const body = await response.json();
      if (body.location !== "/game") {
        throw new Error(body.location ?? "");
      }
      onStart({ location: body.location, white: body.white, black: body.black });
    } catch {
      setError("Brak połączenia z serwerem.");
      setPending(false);
    }
  }

  return (
    <main className="page">
      <form className="lobby" onSubmit={play}>
        <h1>{TITLES[mode] ?? "Partia"}</h1>
        <label className="field">
          Białe
          <input value={white} onChange={(event) => setWhite(event.target.value)} />
        </label>
        <label className="field">
          Czarne
          <input value={black} onChange={(event) => setBlack(event.target.value)} />
        </label>
        <button type="submit" className="start" disabled={pending}>
          Graj
        </button>
        {error && <p className="error">{error}</p>}
      </form>
    </main>
  );
}
