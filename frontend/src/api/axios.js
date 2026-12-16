import axios from "axios";

const api = axios.create({
  baseURL: "https://localhost:8443", // Spring Boot HTTPS
  withCredentials: true,             // send the HttpOnly auth cookie
});

export default api;
