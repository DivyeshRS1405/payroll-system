// Small wrapper around fetch() so every page doesn't have to repeat
// the same "attach token / handle errors" code.

const API_BASE = "/api";

function getToken() {
    return localStorage.getItem("token");
}

function getRole() {
    return localStorage.getItem("role");
}

function getEmail() {
    return localStorage.getItem("email");
}

function isLoggedIn() {
    return !!getToken();
}

function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("email");
    window.location.href = "/index.html";
}

// Redirects to login if there's no token. Call this at the top of every protected page.
function requireLogin() {
    if (!isLoggedIn()) {
        window.location.href = "/index.html";
    }
}

async function apiRequest(path, method = "GET", body = null) {
    const headers = { "Content-Type": "application/json" };
    const token = getToken();
    if (token) {
        headers["Authorization"] = "Bearer " + token;
    }

    const response = await fetch(API_BASE + path, {
        method,
        headers,
        body: body ? JSON.stringify(body) : null
    });

    if (response.status === 401) {
        logout();
        return null;
    }

    const isJson = response.headers.get("content-type")?.includes("application/json");
    const data = isJson ? await response.json() : null;

    if (!response.ok) {
        const message = data && data.message ? data.message : "Something went wrong";
        throw new Error(message);
    }

    return data;
}
