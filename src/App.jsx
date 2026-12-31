
import { BrowserRouter, Routes, Route } from "react-router-dom";

import Home from "./pages/Home";
import ApplicationForm from "./pages/ApplicationForm";
import ApplicationStatus from "./pages/ApplicationStatus";
import CreditScore from "./pages/CreditScore";
import CardDetails from "./pages/CardDetails";
import PinChange from "./pages/PinChange";
import Navbar from "./components/Navbar";
import Footer from "./components/Footer";

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/apply" element={<ApplicationForm />} />
        <Route path="/status" element={<ApplicationStatus />} />
        <Route path="/credit-score" element={<CreditScore />} />
        <Route path="/card-details" element={<CardDetails />} />
        <Route path="/pin-change" element={<PinChange />} />
      </Routes>
      <Footer />
    </BrowserRouter>
  );
}

export default App;
