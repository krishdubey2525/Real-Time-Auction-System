import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
    Gavel,
    User,
    Mail,
    Lock,
    ArrowRight,
    Eye,
    EyeOff,
    ShieldCheck,
    Zap,
    Trophy
} from "lucide-react";

import api from "../services/api";
import "../App.css";

function Register() {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        name: "",
        email: "",
        password: "",
        role: "BUYER"
    });

    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleChange = (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value
        });
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError("");
        setLoading(true);

        try {
            await api.post("/auth/register", formData);

            navigate("/login", {
                state: {
                    registrationSuccess: true
                }
            });
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Registration failed. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">

            <div className="login-brand-panel">

                <Link to="/" className="login-brand-logo">
                    <Gavel size={32} />
                    <span>Auction<span>Hub</span></span>
                </Link>

                <div className="login-brand-content">

                    <span className="login-eyebrow">
                        JOIN THE AUCTION COMMUNITY
                    </span>

                    <h1>
                        Your next win
                        <br />
                        <span>starts here.</span>
                    </h1>

                    <p>
                        Create your account and discover exciting auctions.
                        Bid on products you love or sell items to interested buyers.
                    </p>

                    <div className="login-benefits">

                        <div>
                            <ShieldCheck size={21} />
                            <span>Secure account registration</span>
                        </div>

                        <div>
                            <Zap size={21} />
                            <span>Participate in live auctions</span>
                        </div>

                        <div>
                            <Trophy size={21} />
                            <span>Become a winning bidder</span>
                        </div>

                    </div>

                </div>

                <div className="login-brand-footer">
                    © 2026 AuctionHub. All rights reserved.
                </div>

            </div>

            <div className="login-form-panel">

                <div className="login-form-container">

                    <Link to="/" className="login-mobile-logo">
                        <Gavel size={27} />
                        Auction<span>Hub</span>
                    </Link>

                    <div className="login-heading">
                        <span>GET STARTED</span>
                        <h2>Create your account</h2>
                        <p>Fill in your details to join AuctionHub.</p>
                    </div>

                    <form onSubmit={handleSubmit}>

                        <div className="login-input-group">
                            <label htmlFor="name">Full Name</label>

                            <div className="login-input-wrapper">
                                <User size={19} />

                                <input
                                    id="name"
                                    type="text"
                                    name="name"
                                    placeholder="Enter your full name"
                                    value={formData.name}
                                    onChange={handleChange}
                                    autoComplete="name"
                                    required
                                />
                            </div>
                        </div>

                        <div className="login-input-group">
                            <label htmlFor="email">Email Address</label>

                            <div className="login-input-wrapper">
                                <Mail size={19} />

                                <input
                                    id="email"
                                    type="email"
                                    name="email"
                                    placeholder="you@example.com"
                                    value={formData.email}
                                    onChange={handleChange}
                                    autoComplete="email"
                                    required
                                />
                            </div>
                        </div>

                        <div className="login-input-group">
                            <label htmlFor="password">Password</label>

                            <div className="login-input-wrapper">
                                <Lock size={19} />

                                <input
                                    id="password"
                                    type={showPassword ? "text" : "password"}
                                    name="password"
                                    placeholder="Create a password"
                                    value={formData.password}
                                    onChange={handleChange}
                                    autoComplete="new-password"
                                    required
                                />

                                <button
                                    type="button"
                                    className="password-toggle"
                                    onClick={() => setShowPassword(!showPassword)}
                                    aria-label={showPassword ? "Hide password" : "Show password"}
                                >
                                    {showPassword
                                        ? <EyeOff size={19} />
                                        : <Eye size={19} />
                                    }
                                </button>
                            </div>
                        </div>

                        <div className="login-input-group">
                            <label htmlFor="role">Account Type</label>

                            <div className="login-input-wrapper">
                                <User size={19} />

                                <select
                                    id="role"
                                    name="role"
                                    value={formData.role}
                                    onChange={handleChange}
                                    className="register-role-select"
                                >
                                    <option value="BUYER">Buyer</option>
                                    <option value="SELLER">Seller</option>
                                </select>
                            </div>
                        </div>

                        {error && (
                            <div className="login-error">
                                {error}
                            </div>
                        )}

                        <button
                            type="submit"
                            className="login-submit-btn"
                            disabled={loading}
                        >
                            {loading ? "Creating Account..." : "Create Account"}
                            {!loading && <ArrowRight size={19} />}
                        </button>

                    </form>

                    <div className="login-divider">
                        <span>ALREADY A MEMBER?</span>
                    </div>

                    <p className="login-register-text">
                        Already have an account?
                        <Link to="/login"> Sign In</Link>
                    </p>

                    <Link to="/" className="login-back-home">
                        ← Back to homepage
                    </Link>

                </div>

            </div>

        </div>
    );
}

export default Register;