
import { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import {
    ArrowLeft,
    Gavel,
    Clock,
    Trophy,
    User,
    TrendingUp,
    Timer
} from "lucide-react";

import api from "../services/api";
import "../App.css";

function AuctionDetails() {
    const { auctionId } = useParams();

    const [auction, setAuction] = useState(null);
    const [bids, setBids] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [currentTime, setCurrentTime] = useState(Date.now());

    const [bidAmount, setBidAmount] = useState("");
    const [bidLoading, setBidLoading] = useState(false);
    const [bidMessage, setBidMessage] = useState("");
    const [bidError, setBidError] = useState("");

    const COUNTDOWN_SECONDS = 30;

    const fetchAuctionDetails = useCallback(async () => {
        try {
            setError("");

            const [auctionResponse, bidsResponse] = await Promise.all([
                api.get(`/auctions/${auctionId}`),
                api.get(`/bids/auction/${auctionId}`)
            ]);

            setAuction(auctionResponse.data);

            setBids(
                Array.isArray(bidsResponse.data)
                    ? bidsResponse.data
                    : []
            );

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to load auction details."
            );
        } finally {
            setLoading(false);
        }
    }, [auctionId]);

    useEffect(() => {
        fetchAuctionDetails();

        const timerInterval = setInterval(() => {
            setCurrentTime(Date.now());
        }, 1000);

        // Refresh auction and bid information every second.
        const refreshInterval = setInterval(() => {
            fetchAuctionDetails();
        }, 1000);

        return () => {
            clearInterval(timerInterval);
            clearInterval(refreshInterval);
        };
    }, [fetchAuctionDetails]);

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

    const formatDate = (date) => {
        if (!date) return "Not available";

        return new Date(date).toLocaleString("en-IN", {
            dateStyle: "medium",
            timeStyle: "short"
        });
    };

    // Find the latest bid using its bidTime.
    const getLatestBid = () => {
        if (!bids.length) return null;

        return bids.reduce((latest, current) => {
            return new Date(current.bidTime) >
                new Date(latest.bidTime)
                ? current
                : latest;
        });
    };

    // Calculate the actual auction deadline.
    // It is the earlier of:
    // 1. Original scheduled end time.
    // 2. Latest bid time + 30 seconds.
    const getAuctionDeadline = () => {
        if (!auction?.endTime) return null;

        const scheduledEnd = new Date(auction.endTime).getTime();

        const latestBid = getLatestBid();

        if (!latestBid?.bidTime) {
            return scheduledEnd;
        }

        const countdownEnd =
            new Date(latestBid.bidTime).getTime() +
            COUNTDOWN_SECONDS * 1000;

        return Math.min(scheduledEnd, countdownEnd);
    };

    const getRemainingTime = (targetTime) => {
        if (!targetTime) return null;

        const difference = targetTime - currentTime;

        if (difference <= 0) {
            return {
                days: 0,
                hours: 0,
                minutes: 0,
                seconds: 0,
                expired: true
            };
        }

        const days = Math.floor(
            difference / (1000 * 60 * 60 * 24)
        );

        const hours = Math.floor(
            (difference / (1000 * 60 * 60)) % 24
        );

        const minutes = Math.floor(
            (difference / (1000 * 60)) % 60
        );

        const seconds = Math.floor(
            (difference / 1000) % 60
        );

        return {
            days,
            hours,
            minutes,
            seconds,
            expired: false
        };
    };

    const handlePlaceBid = async (e) => {
        e.preventDefault();

        setBidMessage("");
        setBidError("");

        const amount = Number(bidAmount);

        if (!bidAmount || !Number.isFinite(amount) || amount <= 0) {
            setBidError("Please enter a valid bid amount.");
            return;
        }

        if (amount <= Number(auction.currentPrice)) {
            setBidError(
                `Your bid must be higher than ${formatPrice(auction.currentPrice)}.`
            );
            return;
        }

        try {
            setBidLoading(true);

            const response = await api.post(
                `/bids/auction/${auctionId}`,
                { amount }
            );

            setBidMessage(
                response.data?.message ||
                "Your bid was placed successfully!"
            );

            setBidAmount("");

            await fetchAuctionDetails();

        } catch (err) {
            setBidError(
                err.response?.data?.message ||
                "Unable to place bid. Please try again."
            );
        } finally {
            setBidLoading(false);
        }
    };

    if (loading) {
        return (
            <div className="auction-message">
                Loading auction details...
            </div>
        );
    }

    if (error) {
        return (
            <div className="auction-message auction-error">
                {error}
                <br />
                <Link to="/auctions">Back to Auctions</Link>
            </div>
        );
    }

    if (!auction) return null;

    const status = auction.status?.toUpperCase();

    const isUpcoming = status === "UPCOMING";

    const isLive = ["LIVE", "ACTIVE"].includes(status);

    const latestBid = getLatestBid();

    const auctionDeadline = getAuctionDeadline();

    const remainingTime = getRemainingTime(
        isUpcoming
            ? new Date(auction.startTime).getTime()
            : auctionDeadline
    );

    const timerExpired = remainingTime?.expired;

    const showEnded =
        status === "ENDED" ||
        (isLive && timerExpired);

    const canBid = isLive && !timerExpired;

    const formatTimerNumber = (number) =>
        String(number).padStart(2, "0");

    return (
        <div className="auction-details-page">

            <header className="auction-details-header">
                <Link to="/auctions" className="back-home">
                    <ArrowLeft size={18} />
                    Back to Auctions
                </Link>

                <h1>Auction Details</h1>

                <p>
                    Explore auction information and bidding activity.
                </p>
            </header>

            <main className="auction-details-content">

                <section className="auction-details-card">

                    <div className="auction-details-top">
                        <span className={`database-auction-status status-${auction.status?.toLowerCase()}`}>
                            {showEnded ? "ENDED" : auction.status}
                        </span>

                        <Gavel size={32} />
                    </div>

                    <h2>{auction.title}</h2>

                    <p className="auction-description">
                        {auction.description || "No description available."}
                    </p>

                    {/* Auction Countdown */}

                    <div className={`auction-countdown ${showEnded ? "countdown-ended" : ""}`}>

                        <div className="countdown-heading">
                            <Timer size={22} />

                            <h3>
                                {showEnded
                                    ? "Auction Ended"
                                    : isUpcoming
                                        ? "Auction Starts In"
                                        : latestBid
                                            ? "Bidding Countdown"
                                            : "Time Remaining"}
                            </h3>
                        </div>

                        {showEnded || (remainingTime?.expired && !isUpcoming) ? (
                            <p className="countdown-message">
                                This auction has ended.
                            </p>
                        ) : remainingTime && (
                            <div className="countdown-grid">

                                <div className="countdown-box">
                                    <strong>{formatTimerNumber(remainingTime.days)}</strong>
                                    <span>Days</span>
                                </div>

                                <div className="countdown-box">
                                    <strong>{formatTimerNumber(remainingTime.hours)}</strong>
                                    <span>Hours</span>
                                </div>

                                <div className="countdown-box">
                                    <strong>{formatTimerNumber(remainingTime.minutes)}</strong>
                                    <span>Minutes</span>
                                </div>

                                <div className="countdown-box">
                                    <strong>{formatTimerNumber(remainingTime.seconds)}</strong>
                                    <span>Seconds</span>
                                </div>

                            </div>
                        )}

                        {isLive && latestBid && !showEnded && (
                            <p className="countdown-message">
                                A new bid resets the countdown to 30 seconds.
                            </p>
                        )}

                    </div>

                    <div className="auction-price-grid">

                        <div>
                            <span>Starting Price</span>
                            <h3>{formatPrice(auction.startingPrice)}</h3>
                        </div>

                        <div>
                            <span>Current Price</span>
                            <h3>{formatPrice(auction.currentPrice)}</h3>
                        </div>

                    </div>

                    <div className="auction-detail-row">
                        <Clock size={18} />
                        <div>
                            <span>Start Time</span>
                            <strong>{formatDate(auction.startTime)}</strong>
                        </div>
                    </div>

                    <div className="auction-detail-row">
                        <Clock size={18} />
                        <div>
                            <span>Scheduled End Time</span>
                            <strong>{formatDate(auction.endTime)}</strong>
                        </div>
                    </div>

                    <div className="auction-detail-row">
                        <User size={18} />
                        <div>
                            <span>Seller</span>
                            <strong>{auction.sellerName || "Unknown"}</strong>
                        </div>
                    </div>

                    {auction.winnerName && (
                        <div className="auction-detail-row">
                            <Trophy size={18} />
                            <div>
                                <span>Winner</span>
                                <strong>{auction.winnerName}</strong>
                            </div>
                        </div>
                    )}

                    {canBid && (
                        <form
                            className="place-bid-form"
                            onSubmit={handlePlaceBid}
                        >
                            <h3>
                                <TrendingUp size={20} />
                                Place Your Bid
                            </h3>

                            <p>
                                Current highest price:{" "}
                                <strong>
                                    {formatPrice(auction.currentPrice)}
                                </strong>
                            </p>

                            <input
                                type="number"
                                min="0.01"
                                step="0.01"
                                placeholder="Enter your bid amount"
                                value={bidAmount}
                                onChange={(e) => setBidAmount(e.target.value)}
                                disabled={bidLoading}
                                required
                            />

                            {bidError && (
                                <div className="bid-error">
                                    {bidError}
                                </div>
                            )}

                            {bidMessage && (
                                <div className="bid-success">
                                    {bidMessage}
                                </div>
                            )}

                            <button
                                type="submit"
                                disabled={bidLoading}
                            >
                                {bidLoading ? "Placing Bid..." : "Place Bid"}
                            </button>
                        </form>
                    )}

                    {!canBid && (
                        <div className="bid-unavailable">
                            {showEnded
                                ? "This auction has ended. Bidding is closed."
                                : isUpcoming
                                    ? "Bidding will be available when the auction starts."
                                    : `Bidding is unavailable because this auction is ${auction.status?.toLowerCase()}.`}
                        </div>
                    )}

                    <button
                        className="auction-refresh-btn"
                        onClick={fetchAuctionDetails}
                    >
                        Refresh Details
                    </button>

                </section>

                <section className="bidding-history-section">

                    <div className="bidding-history-heading">
                        <h2>Bidding History</h2>
                        <span>{bids.length} Bids</span>
                    </div>

                    {bids.length === 0 ? (
                        <div className="auction-message">
                            No bids have been placed yet.
                        </div>
                    ) : (

                        <div className="bidding-table-wrapper">

                            <table className="bidding-table">

                                <thead>
                                    <tr>
                                        <th>Bidder</th>
                                        <th>Bid Amount</th>
                                        <th>Bid Time</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {bids.map((bid) => (
                                        <tr key={bid.bidId}>
                                            <td>{bid.bidderName}</td>
                                            <td>{formatPrice(bid.amount)}</td>
                                            <td>{formatDate(bid.bidTime)}</td>
                                        </tr>
                                    ))}
                                </tbody>

                            </table>

                        </div>
                    )}

                </section>

            </main>
        </div>
    );
}

export default AuctionDetails;
