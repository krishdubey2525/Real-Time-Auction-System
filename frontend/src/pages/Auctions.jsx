import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
    Gavel,
    Clock,
    ArrowLeft,
    RefreshCw,
    Search,
    X,
    Plus,
    Trash2
} from "lucide-react";

import api from "../services/api";

function Auctions() {
    const [auctions, setAuctions] = useState([]);
    const [currentUser, setCurrentUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [searchTerm, setSearchTerm] = useState("");
    const [statusFilter, setStatusFilter] = useState("ALL");
    const [deletingId, setDeletingId] = useState(null);

    const fetchAuctions = async () => {
        setLoading(true);
        setError("");

        try {
            const response = await api.get("/auctions");
            setAuctions(Array.isArray(response.data) ? response.data : []);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to load auctions. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    const fetchCurrentUser = async () => {
        try {
            const response = await api.get("/users/me");

            const user =
                response.data?.user ||
                response.data?.data ||
                response.data?.principal ||
                response.data;

            setCurrentUser(user);
        } catch {
            setCurrentUser(null);
        }
    };

    useEffect(() => {
        fetchAuctions();
        fetchCurrentUser();
    }, []);

    const handleDeleteAuction = async (auction) => {
        const confirmed = window.confirm(
            `Are you sure you want to delete "${auction.title}"?\n\nAll bids associated with this auction will also be deleted. This action cannot be undone.`
        );

        if (!confirmed) {
            return;
        }

        setDeletingId(auction.id);
        setError("");

        try {
            await api.delete(`/auctions/${auction.id}`);

            setAuctions((previousAuctions) =>
                previousAuctions.filter(
                    (item) => item.id !== auction.id
                )
            );

            alert("Auction deleted successfully!");
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to delete auction. You can only delete your own auctions."
            );
        } finally {
            setDeletingId(null);
        }
    };

    const formatDate = (date) => {
        if (!date) return "Not available";

        return new Date(date).toLocaleString("en-IN", {
            dateStyle: "medium",
            timeStyle: "short"
        });
    };

    const formatPrice = (price) => {
        if (price === null || price === undefined) {
            return "Not available";
        }

        return Number(price).toLocaleString("en-IN", {
            style: "currency",
            currency: "INR",
            maximumFractionDigits: 2
        });
    };

    const filteredAuctions = useMemo(() => {
        return auctions.filter((auction) => {
            const matchesSearch = auction.title
                ?.toLowerCase()
                .includes(searchTerm.toLowerCase());

            const matchesStatus =
                statusFilter === "ALL" ||
                auction.status?.toUpperCase() === statusFilter;

            return matchesSearch && matchesStatus;
        });
    }, [auctions, searchTerm, statusFilter]);

    const liveCount = auctions.filter(
        (auction) => auction.status?.toUpperCase() === "LIVE" ||
            auction.status?.toUpperCase() === "ACTIVE"
    ).length;

    const upcomingCount = auctions.filter(
        (auction) => auction.status?.toUpperCase() === "UPCOMING"
    ).length;

    const endedCount = auctions.filter(
        (auction) => auction.status?.toUpperCase() === "ENDED"
    ).length;

    const cancelledCount = auctions.filter(
        (auction) => auction.status?.toUpperCase() === "CANCELLED"
    ).length;

    const isSeller =
        currentUser?.role?.toUpperCase() === "SELLER" ||
        currentUser?.role?.toUpperCase() === "ROLE_SELLER" ||
        currentUser?.authorities?.some(
            (auth) => auth.authority === "ROLE_SELLER"
        );

    const clearFilters = () => {
        setSearchTerm("");
        setStatusFilter("ALL");
    };

    return (
        <div className="auctions-page">

            <header className="auctions-header">

                <Link to="/" className="back-home">
                    <ArrowLeft size={18} />
                    Back to Home
                </Link>

                <h1>
                    <Gavel size={30} />
                    All Auctions
                </h1>

                <p>
                    Explore available auctions and find something amazing.
                </p>

            </header>

            <main className="auctions-content">

                <div className="auction-stats">

                    <div className="auction-stat-card">
                        <span>Total Auctions</span>
                        <h2>{auctions.length}</h2>
                    </div>

                    <div className="auction-stat-card">
                        <span>Live Auctions</span>
                        <h2>{liveCount}</h2>
                    </div>

                    <div className="auction-stat-card">
                        <span>Upcoming</span>
                        <h2>{upcomingCount}</h2>
                    </div>

                    <div className="auction-stat-card">
                        <span>Ended</span>
                        <h2>{endedCount}</h2>
                    </div>

                    <div className="auction-stat-card">
                        <span>Cancelled</span>
                        <h2>{cancelledCount}</h2>
                    </div>

                </div>

                <div className="auctions-toolbar">

                    <h2>Browse Auctions</h2>

                    <div className="auctions-toolbar-actions">

                        {isSeller && (
                            <Link
                                to="/create-auction"
                                className="create-auction-nav-btn"
                            >
                                <Plus size={18} />
                                Create Auction
                            </Link>
                        )}

                        <button
                            onClick={fetchAuctions}
                            disabled={loading}
                        >
                            <RefreshCw size={17} />
                            Refresh
                        </button>

                    </div>

                </div>

                <div className="auction-filters">

                    <div className="auction-search">

                        <Search size={19} />

                        <input
                            type="text"
                            placeholder="Search auctions by title..."
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                        />

                        {searchTerm && (
                            <button
                                type="button"
                                onClick={() => setSearchTerm("")}
                                aria-label="Clear search"
                            >
                                <X size={17} />
                            </button>
                        )}

                    </div>

                    <select
                        value={statusFilter}
                        onChange={(e) => setStatusFilter(e.target.value)}
                    >
                        <option value="ALL">All Statuses</option>
                        <option value="LIVE">Live</option>
                        <option value="ACTIVE">Active</option>
                        <option value="UPCOMING">Upcoming</option>
                        <option value="ENDED">Ended</option>
                        <option value="CANCELLED">Cancelled</option>
                    </select>

                    {(searchTerm || statusFilter !== "ALL") && (
                        <button
                            className="clear-filters-btn"
                            onClick={clearFilters}
                        >
                            Clear Filters
                        </button>
                    )}

                </div>

                {loading && (
                    <div className="auction-message">
                        Loading auctions...
                    </div>
                )}

                {error && (
                    <div className="auction-message auction-error">
                        {error}
                    </div>
                )}

                {!loading && !error && auctions.length === 0 && (
                    <div className="auction-message">
                        No auctions found.
                    </div>
                )}

                {!loading && !error && auctions.length > 0 &&
                    filteredAuctions.length === 0 && (
                        <div className="auction-message">
                            No auctions match your search or selected filter.
                            <br />

                            <button
                                className="clear-filters-btn"
                                onClick={clearFilters}
                            >
                                Clear Filters
                            </button>
                        </div>
                    )}

                {!loading && !error && filteredAuctions.length > 0 && (

                    <div className="database-auction-grid">

                        {filteredAuctions.map((auction) => (

                            <article
                                className="database-auction-card"
                                key={auction.id}
                            >

                                <div className="database-auction-icon">
                                    <Gavel size={35} />
                                </div>

                                <div className="database-auction-details">

                                    <span className={`database-auction-status status-${auction.status?.toLowerCase() || "unknown"}`}>
                                        {auction.status || "UNKNOWN"}
                                    </span>

                                    <h3>{auction.title}</h3>

                                    <p>
                                        {auction.description ||
                                            "No description available."}
                                    </p>

                                    <div className="database-auction-price">
                                        <span>Current Price</span>

                                        <strong>
                                            {formatPrice(auction.currentPrice)}
                                        </strong>
                                    </div>

                                    <div className="database-auction-info">

                                        <span>
                                            <Clock size={15} />
                                            Ends: {formatDate(auction.endTime)}
                                        </span>

                                        <span>
                                            Seller: {auction.sellerName || "Unknown"}
                                        </span>

                                    </div>

                                    <div className="auction-card-actions">

                                        <Link
                                            to={`/auctions/${auction.id}`}
                                            className="auction-details-btn"
                                        >
                                            View Details <ArrowLeft size={16} />
                                        </Link>

                                        {isSeller && (
                                            <button
                                                type="button"
                                                className="delete-auction-btn"
                                                onClick={() =>
                                                    handleDeleteAuction(auction)
                                                }
                                                disabled={deletingId === auction.id}
                                            >
                                                <Trash2 size={16} />

                                                {deletingId === auction.id
                                                    ? "Deleting..."
                                                    : "Delete"}
                                            </button>
                                        )}

                                    </div>

                                </div>

                            </article>

                        ))}

                    </div>

                )}

            </main>

        </div>
    );
}

export default Auctions;