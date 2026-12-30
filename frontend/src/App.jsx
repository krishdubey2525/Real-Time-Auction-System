
import "./App.css";

import { BrowserRouter, Routes, Route } from "react-router-dom";

import Home from "./Home";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Auctions from "./pages/Auctions";
import AuctionDetails from "./pages/AuctionDetails";
import CreateAuction from "./pages/CreateAuction";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Home />} />

                <Route path="/login" element={<Login />} />

                <Route path="/register" element={<Register />} />

                <Route path="/auctions" element={<Auctions />} />

                <Route
                    path="/auctions/:auctionId"
                    element={<AuctionDetails />}
                />

                <Route
                    path="/create-auction"
                    element={<CreateAuction />}
                />
            </Routes>
        </BrowserRouter>
    );
}

export default App;
