import { useEffect, useRef, useState } from "react";
import { SkillIcon } from "./game-preparation/Preparation";
import "./game-preparation/preparation.css";
import Piece from "./pieces";

const COLUMNS = ["A", "B", "C", "D", "E", "F", "G", "H"];
const ROWS = ["R8", "R7", "R6", "R5", "R4", "R3", "R2", "R1"];
const PIECE_NAMES = {
  KING: "król",
  QUEEN: "hetman",
  ROOK: "wieża",
  BISHOP: "goniec",
  KNIGHT: "skoczek",
  PAWN: "pion",
};

export default function App({ players }) {
  const [game, setGame] = useState(null);
  const [error, setError] = useState("");
  const [armedSkill, setArmedSkill] = useState(null);
  const [aimedSquare, setAimedSquare] = useState(null);
  const pending = useRef(false);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      for (let attempt = 0; attempt < 40 && !cancelled; attempt += 1) {
        try {
          const response = await fetch("/api/game");
          if (response.ok) {
            const body = await response.json();
            if (!cancelled) {
              setGame(body);
              setError("");
            }
            return;
          }
        } catch {
          // Backend może jeszcze wstawać, szczególnie w Dockerze.
        }
        await new Promise((resolve) => setTimeout(resolve, 400));
      }
      if (!cancelled) {
        setError("Nie udało się wczytać partii. Uruchom backend i odśwież stronę.");
      }
    }

    load();
    return () => {
      cancelled = true;
    };
  }, []);

  async function send(url, options) {
    if (pending.current) {
      return;
    }
    pending.current = true;
    try {
      const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options,
      });
      if (!response.ok) {
        throw new Error(await errorMessage(response));
      }
      setGame(await response.json());
      setError("");
    } catch (err) {
      setError(err instanceof TypeError ? "Brak połączenia z serwerem." : err.message);
    } finally {
      pending.current = false;
      setAimedSquare(null);
    }
  }

  function onSquare(column, row) {
    if (game.mate) {
      return;
    }
    if (armedSkill) {
      if (pending.current) {
        return;
      }
      const skill = armedSkill;
      setArmedSkill(null);
      setAimedSquare({ column, row });
      send("/api/game/skills/use", {
        method: "POST",
        body: JSON.stringify({ skill: skill.name, column, row }),
      });
      return;
    }
    send("/api/game/click", {
      method: "POST",
      body: JSON.stringify({ column, row }),
    });
  }

  function onNewGame() {
    send("/api/game", { method: "POST" });
  }

  function onSkill(skill) {
    if (game.mate) {
      return;
    }
    if (skill.targetsSquare) {
      setArmedSkill((current) => (current?.name === skill.name ? null : skill));
      return;
    }
    setArmedSkill(null);
    send("/api/game/skills/use", {
      method: "POST",
      body: JSON.stringify({ skill: skill.name, column: null, row: null }),
    });
  }

  if (!game) {
    return (
      <main className="page">
        <section className="panel">
          <h1>Szachy</h1>
          <p className="hint">{error || "Ładowanie partii…"}</p>
        </section>
      </main>
    );
  }

  const legal = new Map(game.legalMoves.map((move) => [`${move.column}:${move.row}`, move.capture]));
  const side = game.turn === "WHITE" ? "białe" : "czarne";
  const winner = game.turn === "WHITE" ? "czarne" : "białe";
  const player = game.turn === "WHITE" ? game.playerWhite : game.playerBlack;
  const moves = game.feedback ? game.feedback.split("\n").filter(Boolean) : [];

  return (
    <main className="page">
      <section className="panel">
        <header>
          <div>
            <h1>Szachy</h1>
            {game.mate ? (
              <p className="turn mate">Mat. Wygrały {winner}.</p>
            ) : (
              <p className="turn">
                <span className={`swatch ${game.turn === "WHITE" ? "white" : "black"}`} />
                Teraz grają {side}
              </p>
            )}
          </div>
          <button type="button" className="new-game" onClick={onNewGame}>
            Nowa partia
          </button>
        </header>

        {armedSkill && <p className="hint">Kliknij pole na planszy.</p>}

        <div className="table">
          <aside className="rail moves" aria-label="Ruchy">
            <h2>Ruchy</h2>
            {moves.length > 0 ? (
              <ol>
                {moves.map((move, index) => {
                  const entry = describedMove(move);
                  return (
                    <li key={`${index}-${move}`} className="move-line">
                      {entry.side && <span className={`swatch ${entry.side}`} />}
                      <span>{entry.text}</span>
                    </li>
                  );
                })}
              </ol>
            ) : (
              <p className="rail-empty">Brak</p>
            )}
          </aside>

          <div className="play">
            {players?.black && (
              <p className="seat">
                <span className="swatch black" />
                {players.black}
              </p>
            )}

            <div className="frame">
              <div className="board" aria-label="Szachownica">
              {ROWS.map((row) => (
                <div className="rank" key={row}>
                  {COLUMNS.map((column, index) => {
                  const number = rowNumber(row);
                  const name = `${column}${number}`;
                  const piece = game.board[name];
                  const selected = game.selected?.column === column && game.selected?.row === row;
                  const marked =
                    (game.marked?.column === column && game.marked?.row === row) ||
                    (aimedSquare?.column === column && aimedSquare?.row === row);
                  const capture = legal.get(`${column}:${row}`);
                  const light = (index + number) % 2 === 0;
                  const classes = [
                    "square",
                    light ? "light" : "dark",
                    selected ? "selected" : "",
                    marked ? "skill-mark" : "",
                  ]
                    .filter(Boolean)
                    .join(" ");

                    return (
                      <button
                        key={name}
                        type="button"
                        className={classes}
                        aria-pressed={selected || marked}
                        aria-label={marked ? `${squareLabel(column, number, piece)}, zaznaczone` : squareLabel(column, number, piece)}
                        onClick={() => onSquare(column, row)}
                      >
                        {piece && <Piece type={piece.type} color={piece.color} />}
                        {capture != null && <span className={capture ? "mark capture" : "mark quiet"} />}
                        {column === "A" && <span className="coord rank-label">{number}</span>}
                        {number === 1 && <span className="coord file-label">{column}</span>}
                      </button>
                    );
                  })}
                </div>
              ))}
              </div>
            </div>

            {players?.white && (
              <p className="seat">
                <span className="swatch white" />
                {players.white}
              </p>
            )}

            <p className="hint">
              Kliknij figurę gracza przy ruchu. Kropka oznacza wolne pole, obręcz bicie. Inne pole
              cofa zaznaczenie. Pion na końcu planszy staje się hetmanem. Przy macie partia się kończy.
            </p>
            {error && <p className="error">{error}</p>}
          </div>

          <aside className="rail stats" aria-label="Statystyki">
            <h2>Statystyki</h2>
            <dl>
              <div className="stat">
                <dt>Energia</dt>
                <dd>{player?.energy ?? 0}</dd>
              </div>
            </dl>
            {player?.skills?.length > 0 && (
              <div className="skill-row cast-skills">
                {player.skills.map((skill, index) => (
                  <button
                    key={`${skill.name}-${index}`}
                    type="button"
                    className={armedSkill?.name === skill.name ? "skill-card skill-armed" : "skill-card"}
                    title={skill.description}
                    aria-pressed={armedSkill?.name === skill.name}
                    disabled={game.mate || player.energy < skill.energyCost}
                    onClick={() => onSkill(skill)}
                  >
                    <SkillIcon name={skill.name} />
                    <span className="skill-card-name">{skillLabel(skill.name)}</span>
                    <span className="skill-card-cost energy-cost">{skill.energyCost} energii</span>
                  </button>
                ))}
              </div>
            )}
          </aside>
        </div>
      </section>
    </main>
  );
}

function skillLabel(name) {
  if (name === "MOVE_HISTORY") {
    return "Move history";
  }
  return name;
}

function describedMove(line) {
  if (line.startsWith("WHITE ")) {
    return { side: "white", text: labelAction(line.slice("WHITE ".length)) };
  }
  if (line.startsWith("BLACK ")) {
    return { side: "black", text: labelAction(line.slice("BLACK ".length)) };
  }
  return { side: null, text: line };
}

function labelAction(text) {
  const space = text.indexOf(" ");
  const name = space === -1 ? text : text.slice(0, space);
  const rest = space === -1 ? "" : text.slice(space);
  return skillLabel(name) + rest;
}

function rowNumber(row) {
  return Number(row.slice(1));
}

async function errorMessage(response) {
  try {
    const body = await response.json();
    if (typeof body?.message === "string" && body.message) {
      return body.message;
    }
    if (typeof body?.detail === "string" && body.detail) {
      return body.detail;
    }
  } catch {
    // Odpowiedź bez JSON, na przykład przy zerwanym połączeniu po statusie.
  }
  return "Nie udało się wykonać akcji.";
}

function squareLabel(column, rank, piece) {
  const square = `${column}${rank}`;
  if (!piece) {
    return square;
  }
  const side = piece.color === "WHITE" ? "białych" : "czarnych";
  const name = PIECE_NAMES[piece.type] ?? piece.type.toLowerCase();
  return `${square}, ${name} ${side}`;
}
