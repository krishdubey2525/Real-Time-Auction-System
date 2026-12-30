import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
    ArrowLeft,
    Gavel,
    Calendar,
    IndianRupee,
    Package,
    FileText,
    Clock,
    Sparkles
} from "lucide-react";

import api from "../services/api";
import "../App.css";

function CreateAuction() {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        title: "",
        description: "",
        startingPrice: "",
        startDate: "",
        startHour: "10",
        startMinute: "00",
        endDate: "",
        endHour: "18",
        endMinute: "00"
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        if (!formData.title.trim()) {
            setError("Please enter an auction title.");
            return;
        }

        if (!formData.description.trim()) {
            setError("Please enter a product description.");
            return;
        }

        if (Number(formData.startingPrice) <= 0) {
            setError("Starting price must be greater than zero.");
            return;
        }

        if (!formData.startDate || !formData.endDate) {
            setError("Please select both auction dates.");
            return;
        }

        const startTime = `${formData.startHour}:${formData.startMinute}`;
        const endTime = `${formData.endHour}:${formData.endMinute}`;

        const startDateTime = `${formData.startDate}T${startTime}:00`;
        const endDateTime = `${formData.endDate}T${endTime}:00`;

        const start = new Date(startDateTime);
        const end = new Date(endDateTime);

        if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime())) {
            setError("Please enter valid auction dates and times.");
            return;
        }

        if (start <= new Date()) {
            setError("Start time must be in the future.");
            return;
        }

        if (end <= start) {
            setError("End time must be after start time.");
            return;
        }

        try {
            setLoading(true);

            await api.post("/auctions", {
                title: formData.title.trim(),
                description: formData.description.trim(),
                startingPrice: Number(formData.startingPrice),
                startTime: startDateTime,
                endTime: endDateTime
            });

            alert("Auction created successfully!");
            navigate("/auctions");

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to create auction. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    const renderTimeDropdown = (prefix, hourValue, minuteValue) => (
        <div className="auction-time-selectors">

            <select
                name={`${prefix}Hour`}
                value={hourValue}
                onChange={handleChange}
                required
                aria-label={`${prefix} hour`}
            >
                {Array.from({ length: 24 }, (_, i) => {
                    const hour = String(i).padStart(2, "0");

                    return (
                        <option key={hour} value={hour}>
                            {hour}
                        </option>
                    );
                })}
            </select>

            <span className="auction-time-separator">:</span>

            <select
                name={`${prefix}Minute`}
                value={minuteValue}
                onChange={handleChange}
                required
                aria-label={`${prefix} minute`}
            >
                {Array.from({ length: 60 }, (_, i) => {
                    const minute = String(i).padStart(2, "0");

                    return (
                        <option key={minute} value={minute}>
                            {minute}
                        </option>
                    );
                })}
            </select>

        </div>
    );

    return (
        <div className="create-auction-page">

            <div className="create-auction-container">

                <Link to="/auctions" className="create-back-link">
                    <ArrowLeft size={17} />
                    Back to Auctions
                </Link>

                <div className="create-auction-layout">

                    <div className="create-auction-intro">

                        <div className="create-intro-badge">
                            <Sparkles size={14} />
                            SELL WITH CONFIDENCE
                        </div>

                        <h1>
                            Create Your
                            <span> Auction.</span>
                        </h1>

                        <p>
                            Give your product the spotlight it deserves.
                            Set your starting price, choose your auction
                            duration, and let buyers compete.
                        </p>

                        <div className="create-intro-points">

                            <div>
                                <Gavel size={19} />
                                <span>Reach interested buyers</span>
                            </div>

                            <div>
                                <Clock size={19} />
                                <span>Choose your auction duration</span>
                            </div>

                            <div>
                                <IndianRupee size={19} />
                                <span>Set your starting price</span>
                            </div>

                        </div>
                    </div>

                    <div className="create-auction-card">

                        <div className="create-card-heading">

                            <div className="create-card-icon">
                                <Gavel size={23} />
                            </div>

                            <div>
                                <h2>New Auction Details</h2>
                                <p>
                                    Fill in the information below to get started.
                                </p>
                            </div>

                        </div>

                        <form
                            className="create-auction-form"
                            onSubmit={handleSubmit}
                        >

                            <div className="create-field">
                                <label htmlFor="title">
                                    <Package size={16} />
                                    Auction Title
                                </label>

                                <input
                                    id="title"
                                    type="text"
                                    name="title"
                                    placeholder="e.g. Dell Gaming Laptop"
                                    value={formData.title}
                                    onChange={handleChange}
                                    required
                                    maxLength={150}
                                />
                            </div>

                            <div className="create-field">
                                <label htmlFor="description">
                                    <FileText size={16} />
                                    Product Description
                                </label>

                                <textarea
                                    id="description"
                                    name="description"
                                    placeholder="Describe your product, its condition, features and specifications..."
                                    value={formData.description}
                                    onChange={handleChange}
                                    required
                                    rows={4}
                                />
                            </div>

                            <div className="create-field">
                                <label htmlFor="startingPrice">
                                    <IndianRupee size={16} />
                                    Starting Price
                                </label>

                                <div className="create-price-wrapper">
                                    <span>₹</span>

                                    <input
                                        id="startingPrice"
                                        type="number"
                                        name="startingPrice"
                                        placeholder="50,000"
                                        value={formData.startingPrice}
                                        onChange={handleChange}
                                        min="0.01"
                                        step="0.01"
                                        required
                                    />
                                </div>

                                <small>
                                    Enter the minimum amount at which bidding begins.
                                </small>
                            </div>

                            <div className="create-date-heading">
                                <Calendar size={17} />
                                Auction Schedule
                            </div>

                            <div className="create-auction-time-grid">

                                <div className="create-field">
                                    <label htmlFor="startDate">
                                        Start Date
                                    </label>

                                    <input
                                        id="startDate"
                                        type="date"
                                        name="startDate"
                                        value={formData.startDate}
                                        onChange={handleChange}
                                        required
                                    />
                                </div>

                                <div className="create-field">
                                    <label>Start Time</label>

                                    {renderTimeDropdown(
                                        "start",
                                        formData.startHour,
                                        formData.startMinute
                                    )}
                                </div>

                                <div className="create-field">
                                    <label htmlFor="endDate">
                                        End Date
                                    </label>

                                    <input
                                        id="endDate"
                                        type="date"
                                        name="endDate"
                                        value={formData.endDate}
                                        onChange={handleChange}
                                        required
                                    />
                                </div>

                                <div className="create-field">
                                    <label>End Time</label>

                                    {renderTimeDropdown(
                                        "end",
                                        formData.endHour,
                                        formData.endMinute
                                    )}
                                </div>

                            </div>

                            {error && (
                                <div className="create-auction-error">
                                    {error}
                                </div>
                            )}

                            <button
                                type="submit"
                                className="create-auction-submit"
                                disabled={loading}
                            >
                                <Gavel size={18} />

                                {loading
                                    ? "Creating Auction..."
                                    : "Publish Auction"}
                            </button>

                            <p className="create-form-note">
                                Please review your auction details before publishing.
                            </p>

                        </form>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default CreateAuction;