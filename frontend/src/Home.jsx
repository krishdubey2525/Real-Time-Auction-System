
import { useEffect, useState } from "react";

import {
  Gavel,
  Clock,
  ArrowRight,
  Laptop,
  Watch,
  Camera,
  Car,
  Menu,
  Heart,
  LogOut,
  UserCircle
} from "lucide-react";

import { Link } from "react-router-dom";
import api from "./services/api";
import "./App.css";

const auctions = [
  {
    id: 1,
    title: "Dell Gaming Laptop",
    category: "Electronics",
    price: "₹45,000",
    bids: 12,
    time: "2 hours left",
    image: "https://images.unsplash.com/photo-1593642702821-c8da6771f0c6?w=600"
  },
  {
    id: 2,
    title: "Premium Smart Watch",
    category: "Accessories",
    price: "₹8,500",
    bids: 8,
    time: "5 hours left",
    image: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600"
  },
  {
    id: 3,
    title: "Professional Camera",
    category: "Photography",
    price: "₹32,000",
    bids: 15,
    time: "1 day left",
    image: "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600"
  }
];

const categories = [
  { name: "Electronics", icon: Laptop },
  { name: "Watches", icon: Watch },
  { name: "Photography", icon: Camera },
  { name: "Vehicles", icon: Car }
];

function Home() {

  const [currentUser, setCurrentUser] = useState(null);
  const [loggingOut, setLoggingOut] = useState(false);

  useEffect(() => {
    fetchCurrentUser();
  }, []);

  const fetchCurrentUser = async () => {
    try {
      const response = await api.get("/users/me");

      const data = response.data;

      const userData =
        data.user ||
        data.data ||
        data.principal ||
        data;

      const role =
        userData.role ||
        userData.authorities?.[0]?.authority?.replace("ROLE_", "") ||
        "";

      setCurrentUser({
        name:
          userData.name ||
          userData.fullName ||
          userData.username ||
          userData.email ||
          "User",
        role: role
      });

    } catch (error) {
      setCurrentUser(null);
    }
  };

  const handleLogout = async () => {

    try {
      setLoggingOut(true);

      await api.post("/auth/logout");

      setCurrentUser(null);

    } catch (error) {
      console.error("Logout failed:", error);
      alert("Unable to logout. Please try again.");
    } finally {
      setLoggingOut(false);
    }
  };

  return (
    <div className="app">

      <nav className="navbar">

        <Link to="/" className="logo">
          <Gavel size={28} />
          <span>
            Auction<span className="logo-highlight">Hub</span>
          </span>
        </Link>

        <div className="nav-links">
          <Link to="/">Home</Link>
          <Link to="/auctions">Auctions</Link>
          <a href="#categories">Categories</a>
        </div>

        <div className="nav-actions">

          {currentUser ? (

            <>
              <div className="user-profile">
                <UserCircle size={22} />

                <div className="user-profile-info">
                  <span className="user-profile-name">
                    {currentUser.name}
                  </span>

                  <span className="user-profile-role">
                    {currentUser.role}
                  </span>
                </div>
              </div>

              <button
                className="btn-logout"
                onClick={handleLogout}
                disabled={loggingOut}
              >
                <LogOut size={17} />
                {loggingOut ? "Logging out..." : "Logout"}
              </button>
            </>

          ) : (

            <>
              <Link to="/login" className="btn-login">
                Login
              </Link>

              <Link to="/register" className="btn-primary">
                Get Started
              </Link>
            </>

          )}

        </div>

        <Menu className="mobile-menu" size={26} />

      </nav>

      <section className="hero">

        <div className="hero-content">

          <span className="hero-tag">
            <span className="live-dot"></span>
            LIVE AUCTIONS ARE HAPPENING
          </span>

          <h1>
            Discover. Bid.
            <span> Own Something Amazing.</span>
          </h1>

          <p>
            Explore exclusive products, compete with other bidders,
            and win amazing deals through real-time online auctions.
          </p>

          <div className="hero-buttons">

            <a href="#auctions" className="primary-btn">
              Explore Auctions <ArrowRight size={18} />
            </a>

            <button className="secondary-btn">
              How It Works
            </button>

          </div>

          <div className="hero-stats">

            <div>
              <h3>1,200+</h3>
              <span>Active Auctions</span>
            </div>

            <div>
              <h3>8,500+</h3>
              <span>Registered Users</span>
            </div>

            <div>
              <h3>₹25L+</h3>
              <span>Total Bids</span>
            </div>

          </div>

        </div>

      </section>

      <section className="categories-section" id="categories">

        <div className="section-heading">
          <div>
            <span className="section-tag">EXPLORE</span>
            <h2>Browse Categories</h2>
          </div>
        </div>

        <div className="category-grid">

          {categories.map((category) => {
            const Icon = category.icon;

            return (
              <div className="category-card" key={category.name}>
                <Icon size={30} />
                <h3>{category.name}</h3>
                <ArrowRight size={18} />
              </div>
            );
          })}

        </div>

      </section>

      <section className="auctions-section" id="auctions">

        <div className="section-heading">

          <div>
            <span className="section-tag">HANDPICKED FOR YOU</span>
            <h2>Featured Auctions</h2>
            <p>Discover products and place your winning bid.</p>
          </div>

          <Link to="/auctions" className="view-all-btn">
            View All <ArrowRight size={18} />
          </Link>

        </div>

        <div className="auction-grid">

          {auctions.map((auction) => (

            <div className="auction-card" key={auction.id}>

              <div className="auction-image">

                <img src={auction.image} alt={auction.title} />

                <span className="auction-status">
                  <span className="live-dot"></span>
                  Live
                </span>

                <button className="wishlist-btn">
                  <Heart size={19} />
                </button>

              </div>

              <div className="auction-details">

                <span className="auction-category">
                  {auction.category}
                </span>

                <h3>{auction.title}</h3>

                <div className="auction-info">

                  <div>
                    <span>Current Bid</span>
                    <h2>{auction.price}</h2>
                  </div>

                  <div className="bid-count">
                    <span>Bids</span>
                    <h3>{auction.bids}</h3>
                  </div>

                </div>

                <div className="auction-footer">

                  <span>
                    <Clock size={16} />
                    {auction.time}
                  </span>

                  <button>
                    Place Bid <ArrowRight size={16} />
                  </button>

                </div>

              </div>

            </div>

          ))}

        </div>

      </section>

      <footer className="footer">

        <div className="logo">
          <Gavel size={25} />
          <span>
            Auction<span className="logo-highlight">Hub</span>
          </span>
        </div>

        <p>© 2026 AuctionHub. All rights reserved.</p>

      </footer>

    </div>
  );
}

export default Home;
