import { useEffect, useRef } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

// Lab 9: client id comes from .env (VITE_ prefix makes Vite expose it to the browser)
const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

export default function GoogleLoginButton() {
  const buttonRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    async function handleCredentialResponse(response) {
      try {
        // response.credential is a JWT (Google ID token) -> backend verifies it
        await api.post("/api/auth/google", { credential: response.credential });
        console.log("Logged in via Google");
        navigate("/restaurant");
      } catch (err) {
        console.error("Google login failed", err);
      }
    }

    function render() {
      window.google.accounts.id.initialize({
        client_id: GOOGLE_CLIENT_ID,
        callback: handleCredentialResponse,
      });
      window.google.accounts.id.renderButton(buttonRef.current, {
        theme: "outline",
        size: "large",
        text: "continue_with",
        shape: "rectangular",
        width: 240,
      });
    }

    // the GSI script loads async; wait for it instead of silently rendering nothing
    if (window.google) { render(); return; }
    const timer = setInterval(() => {
      if (window.google && buttonRef.current) { clearInterval(timer); render(); }
    }, 100);
    return () => clearInterval(timer);
  }, [navigate]);

  return <div ref={buttonRef}></div>;
}
