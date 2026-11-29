

import { BrowserRouter, Route, Routes } from "react-router";
import "./App.css";
import LoginPage from "./components/LoginPage";
import Office from "./components/Office";

function App() {
  return (
    <BrowserRouter>
      <main className="app-shell">
        <Routes>
          <Route element={<LoginPage />} path="/" />
          <Route element={<Office />} path="/office" />
        </Routes>
      </main>
    </BrowserRouter>
  );
}

export default App;
