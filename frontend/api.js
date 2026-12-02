class ChessApiClient {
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
