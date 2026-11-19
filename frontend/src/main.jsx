import { StrictMode, useState } from "react";
import { createRoot } from "react-dom/client";
import App from "./App";
import Preparation from "./game-preparation/Preparation";
import Lobby from "./lobby/Lobby";
import "./styles.css";

function Root() {
  const [place, setPlace] = useState({ location: "/" });
  if (place.location === "/game") {
    return <App players={{ white: place.white, black: place.black }} />;
  }
  if (place.location === "/preparation") {
    return <Preparation mode={place.mode} onStart={setPlace} />;
  }
  return <Lobby onEnter={setPlace} />;
}

createRoot(document.getElementById("root")).render(
  <StrictMode>
    <Root />
  </StrictMode>
);
