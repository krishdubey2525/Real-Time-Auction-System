import { useState } from "react";

import { Link, useNavigate, useLocation } from "react-router-dom";
import {
    Gavel,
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

function Login() {
    const navigate = useNavigate();
    const location = useLocation();

    const [formData, setFormData] = useState({
        email: "",
        password: ""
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
            const response = await api.post("/auth/login", formData);

            navigate("/", {
                state: {
                    loginSuccess: true,
                    user: response.data
                }
            });
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Login failed. Please check your email and password."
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
                        YOUR NEXT GREAT FIND STARTS HERE
                    </span>

                    <h1>
                        Discover deals.
                        <br />
                        <span>Make them yours.</span>
                    </h1>

                    <p>
                        Join the excitement of live auctions.
                        Discover unique products, compete with bidders,
                        and win something amazing.
                    </p>

                    <div className="login-benefits">

                        <div>
                            <ShieldCheck size={21} />
                            <span>Secure bidding experience</span>
                        </div>

                        <div>
                            <Zap size={21} />
                            <span>Real-time auction updates</span>
                        </div>

                        <div>
                            <Trophy size={21} />
                            <span>Win products you love</span>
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
                        <span>WELCOME BACK</span>
                        <h2>Sign in to your account</h2>
                        <p>Enter your details to continue your auction journey.</p>
                    </div>

                    {location.state?.registrationSuccess && (
                        <div className="login-success">
                            Account created successfully. Please log in.
                        </div>
                    )}

                    <form onSubmit={handleSubmit}>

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
                                    placeholder="Enter your password"
                                    value={formData.password}
                                    onChange={handleChange}
                                    autoComplete="current-password"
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
                            {loading ? "Signing in..." : "Sign In"}
                            {!loading && <ArrowRight size={19} />}
                        </button>

                    </form>

                    <div className="login-divider">
                        <span>NEW TO AUCTIONHUB?</span>
                    </div>

                    <p className="login-register-text">
                        Don't have an account?
                        <Link to="/register"> Create an account</Link>
                    </p>

                    <Link to="/" className="login-back-home">
                        ← Back to homepage
                    </Link>

                </div>

            </div>

        </div>
    );
}

export default Login;