import { useEffect, useState } from "react";
import "./preparation.css";

const TITLES = {
  CASUAL: "Zwykła",
  RANKED: "Rankingowa",
  LOCAL: "Przy 1 PC",
};

export default function Preparation({ mode, onStart }) {
  const [whiteName, setWhiteName] = useState("gracz1");
  const [blackName, setBlackName] = useState("gracz2");
  const [skills, setSkills] = useState([]);
  const [white, setWhite] = useState(null);
  const [black, setBlack] = useState(null);
  const [turn, setTurn] = useState("WHITE");
  const [selected, setSelected] = useState(null);
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      try {
        const opened = await fetch("/api/preparation/open", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ white: "gracz1", black: "gracz2" }),
        });
        if (!opened.ok) {
          throw new Error(String(opened.status));
        }
        const [catalog, whitePlayer, blackPlayer] = await Promise.all([
          readJson("/api/preparation/skills"),
          readJson("/api/preparation/players/WHITE"),
          readJson("/api/preparation/players/BLACK"),
        ]);
        if (cancelled) {
          return;
        }
        setSkills(catalog);
        setWhite(whitePlayer);
        setBlack(blackPlayer);
        setReady(true);
      } catch {
        if (!cancelled) {
          setError("Brak połączenia z serwerem.");
        }
      }
    }

    load();
    return () => {
      cancelled = true;
    };
  }, []);

  function selectShop(skill) {
    setSelected({ skill, fromShop: true });
    setError("");
  }

  function selectOwned(skill) {
    setSelected({ skill, fromShop: false });
    setError("");
  }

  function pass() {
    setTurn((current) => (current === "WHITE" ? "BLACK" : "WHITE"));
    setSelected(null);
  }

  async function buy(skill) {
    if (pending || !ready) {
      return;
    }
    setPending(true);
    setError("");
    try {
      const response = await fetch("/api/preparation/skills/buy", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ color: turn, skill: skill.name }),
      });
      if (!response.ok) {
        throw new Error(String(response.status));
      }
      const player = await response.json();
      if (player.color === "WHITE") {
        setWhite(player);
      } else {
        setBlack(player);
      }
      setTurn(turn === "WHITE" ? "BLACK" : "WHITE");
      setSelected(null);
    } catch (caught) {
      setError(caught.message === "400" ? "Za mało monet." : "Brak połączenia z serwerem.");
    } finally {
      setPending(false);
    }
  }

  async function next() {
    if (pending) {
      return;
    }
    setPending(true);
    setError("");
    try {
      const response = await fetch("/api/preparation", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ white: whiteName, black: blackName }),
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

  const buyer = turn === "WHITE" ? white : black;
  const side = turn === "WHITE" ? "białe" : "czarne";

  return (
    <main className="page">
      <section className="preparation">
        <div className="preparation-head">
          <h1>{TITLES[mode] ?? "Partia"}</h1>
          <p className="turn">
            <span className={`swatch ${turn === "WHITE" ? "white" : "black"}`} />
            Teraz kupują {side}
          </p>
        </div>

        <section className="prep-box shop">
          <h2>Dostępne skille</h2>
          <div className="skill-row">
            {skills.map((skill) => (
              <SkillCard key={skill.name} skill={skill} onSelect={selectShop} />
            ))}
          </div>
          {!ready && !error && <p className="empty">Ładowanie skilli…</p>}
        </section>

        <div className="rosters">
          <Roster
            color="WHITE"
            name={whiteName}
            onName={setWhiteName}
            player={white}
            active={turn === "WHITE"}
            onSelect={selectOwned}
            onPass={pass}
          />
          <Roster
            color="BLACK"
            name={blackName}
            onName={setBlackName}
            player={black}
            active={turn === "BLACK"}
            onSelect={selectOwned}
            onPass={pass}
          />
        </div>

        <button type="button" className="start preparation-next" onClick={next} disabled={pending || !ready}>
          Dalej
        </button>
        {error && <p className="error">{error}</p>}
      </section>

      {selected && (
        <SkillPopup
          skill={selected.skill}
          fromShop={selected.fromShop}
          buyer={buyer}
          side={side}
          pending={pending}
          onBuy={() => buy(selected.skill)}
          onClose={() => setSelected(null)}
        />
      )}
    </main>
  );
}

function Roster({ color, name, onName, player, active, onSelect, onPass }) {
  const light = color === "WHITE";
  const label = light ? "Białe" : "Czarne";

  return (
    <section className={active ? "prep-box roster active" : "prep-box roster"}>
      <div className="roster-head">
        <span className={light ? "swatch white" : "swatch black"} />
        <PawnIcon light={light} />
        <label className="roster-name">
          {label}
          <input value={name} onChange={(event) => onName(event.target.value)} aria-label={`Imię, ${label}`} />
        </label>
        <span className="coins">
          <CoinIcon />
          {player ? player.coins : "–"}
        </span>
      </div>
      <div className="skill-row">
        {player?.skills.length ? (
          player.skills.map((skill, index) => (
            <SkillCard key={`${skill.name}-${index}`} skill={skill} onSelect={onSelect} />
          ))
        ) : (
          <p className="empty">Brak kupionych skilli.</p>
        )}
      </div>
      {active && (
        <button type="button" className="new-game" onClick={onPass}>
          Oddaj turę
        </button>
      )}
    </section>
  );
}

function SkillCard({ skill, onSelect }) {
  return (
    <button type="button" className="skill-card" onClick={() => onSelect(skill)}>
      <SkillIcon name={skill.name} />
      <span className="skill-card-name">{skill.name}</span>
      <span className="skill-card-cost">
        <CoinIcon />
        {skill.cost}
      </span>
      <span className="skill-card-cost energy-cost">{skill.energyCost} energii</span>
    </button>
  );
}

function SkillPopup({ skill, fromShop, buyer, side, pending, onBuy, onClose }) {
  const affordable = buyer != null && buyer.coins >= skill.cost;

  useEffect(() => {
    function onKey(event) {
      if (event.key === "Escape") {
        onClose();
      }
    }
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [onClose]);

  return (
    <div className="popup-backdrop" onClick={onClose}>
      <div
        className="popup"
        role="dialog"
        aria-modal="true"
        aria-labelledby="skill-popup-title"
        onClick={(event) => event.stopPropagation()}
      >
        <SkillIcon name={skill.name} />
        <h2 id="skill-popup-title">{skill.name}</h2>
        <p className="skill-card-cost popup-cost">
          <CoinIcon />
          {skill.cost}
          <span className="energy-cost">{skill.energyCost} energii</span>
        </p>
        <p className="popup-description">{skill.description}</p>
        {fromShop && (
          <p className="popup-turn">
            Kupują {side}
            {!affordable && ", za mało monet"}
          </p>
        )}
        <div className="popup-actions">
          {fromShop && (
            <button type="button" className="start" onClick={onBuy} disabled={pending || !affordable}>
              Kup
            </button>
          )}
          <button type="button" className="new-game" onClick={onClose}>
            Zamknij
          </button>
        </div>
      </div>
    </div>
  );
}

export function SkillIcon({ name }) {
  const common = {
    className: "skill-icon",
    viewBox: "0 0 24 24",
    fill: "none",
    stroke: "currentColor",
    strokeWidth: "1.6",
    strokeLinejoin: "round",
    strokeLinecap: "round",
    "aria-hidden": true,
  };
  if (name === "MOVE_HISTORY") {
    return (
      <svg {...common}>
        <path d="M8 6.5h11M8 12h11M8 17.5h11" />
        <circle cx="4.2" cy="6.5" r="1.15" fill="currentColor" stroke="none" />
        <circle cx="4.2" cy="12" r="1.15" fill="currentColor" stroke="none" />
        <circle cx="4.2" cy="17.5" r="1.15" fill="currentColor" stroke="none" />
      </svg>
    );
  }
  if (name === "WHAT_CLICKED") {
    return (
      <svg {...common}>
        <circle cx="12" cy="12" r="3.2" />
        <path d="M12 2.8v3.2M12 18v3.2M2.8 12h3.2M18 12h3.2" />
      </svg>
    );
  }
  return (
    <svg {...common}>
      <path d="M12 2.4 13.7 8.7 20 10.4 13.7 12.1 12 18.4 10.3 12.1 4 10.4 10.3 8.7z" />
    </svg>
  );
}

function CoinIcon() {
  return (
    <svg className="coin-icon" viewBox="0 0 24 24" aria-hidden="true">
      <circle cx="12" cy="12" r="9" fill="#f0d56c" />
      <circle cx="12" cy="12" r="5.5" fill="none" stroke="#8a6a1d" strokeWidth="1.5" />
    </svg>
  );
}

function PawnIcon({ light }) {
  const fill = light ? "#f7f3ea" : "#1c1c1c";
  const stroke = light ? "#2a241c" : "#f7f3ea";
  return (
    <svg className="pawn-icon" viewBox="0 0 24 24" aria-hidden="true">
      <circle cx="12" cy="7.2" r="3.1" fill={fill} stroke={stroke} strokeWidth="1.6" />
      <path d="M8.2 20h7.6l-1.1-4.4a3.8 3.8 0 0 0-5.4 0z" fill={fill} stroke={stroke} strokeWidth="1.6" strokeLinejoin="round" />
    </svg>
  );
}

async function readJson(url) {
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error(String(response.status));
  }
  return response.json();
}
