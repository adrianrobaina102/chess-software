class ChessApiClient {
    constructor(authBaseUrl = 'http://localhost:7071') {
        this.authBaseUrl = authBaseUrl;
    }

    async register(username, password) {
        return this.#authRequest('/api/register', { username, password });
    }

    async login(username, password) {
        return this.#authRequest('/api/auth/login', { username, password });
    }

    async #authRequest(path, body) {
        const response = await fetch(`${this.authBaseUrl}${path}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
            return { ok: false, status: response.status, error: payload.error || `HTTP ${response.status}` };
        }
        return { ok: true, status: response.status, data: payload };
    }

    async getGame(id) {
        const response = await fetch(`/api/games?id=${encodeURIComponent(id)}`);
        if (response.status === 404) {
            return null;
        }
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return response.json();
    }

    async createGame() {
        const response = await fetch('/api/games', { method: 'POST' });
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return response.json();
    }

    async getAvailableMoves(fen, squareName) {
        const url = `/api/board/moves?board=${encodeURIComponent(fen)}&square=${encodeURIComponent(squareName)}`;
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        const moves = await response.json();
        return Array.isArray(moves) ? moves : [];
    }

    async playMove(id, uciMove) {
        const url = `/api/games?id=${encodeURIComponent(id)}&move=${encodeURIComponent(uciMove)}`;
        const response = await fetch(url, { method: 'PUT' });
        if (response.status === 400) {
            return { ok: false, invalid: true };
        }
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return { ok: true, data: await response.json() };
    }
}
