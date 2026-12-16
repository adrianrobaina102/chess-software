class ChessApiClient {
    constructor() {
        const viaGateway = window.location.port === '' || window.location.port === '80';
        this.gameBaseUrl = viaGateway ? '/api/v1/game' : 'http://localhost:7070';
        this.authBaseUrl = viaGateway ? '/api/v1/auth_service' : 'http://localhost:7071';
        this.playerBaseUrl = viaGateway ? '/api/v1/player_service' : 'http://localhost:7072';
        this.matchBaseUrl = viaGateway ? '/api/v1/match_service' : 'http://localhost:7073';
    }

    async createMatch(whitePlayerId, timeControl = 'FIVE_MINUTES', hostColor = 'WHITE') {
        const response = await fetch(`${this.matchBaseUrl}/api/matches`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ whitePlayerId, timeControl, hostColor })
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
            return { ok: false, error: payload.error || `HTTP ${response.status}` };
        }
        return { ok: true, data: payload };
    }

    async joinMatch(code, blackPlayerId) {
        const response = await fetch(`${this.matchBaseUrl}/api/matches/join`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ code, blackPlayerId })
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
            return { ok: false, error: payload.error || `HTTP ${response.status}` };
        }
        return { ok: true, data: payload };
    }

    async getMatch(code) {
        const response = await fetch(`${this.matchBaseUrl}/api/matches/${encodeURIComponent(code)}`);
        if (response.status === 404) return null;
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return response.json();
    }

    async getMatchHistory(playerId) {
        const response = await fetch(`${this.matchBaseUrl}/api/matches/history/${encodeURIComponent(playerId)}`);
        if (!response.ok) return [];
        return response.json();
    }

    async tickMatchClock(idMatch, side) {
        const response = await fetch(
            `${this.matchBaseUrl}/api/matches/${encodeURIComponent(idMatch)}/tick?side=${encodeURIComponent(side)}`,
            { method: 'POST' }
        );
        if (!response.ok) return null;
        return response.json();
    }

    async finishMatch(idMatch, winner) {
        const response = await fetch(`${this.matchBaseUrl}/api/matches/finish`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ idMatch, winner })
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
            return { ok: false, error: payload.error || `HTTP ${response.status}` };
        }
        return { ok: true, data: payload };
    }

    async offerDraw(idMatch, playerId) {
        const response = await fetch(`${this.matchBaseUrl}/api/matches/${encodeURIComponent(idMatch)}/draw/offer`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ playerId })
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
            return { ok: false, error: payload.error || `HTTP ${response.status}` };
        }
        return { ok: true, data: payload };
    }

    async respondDraw(idMatch, playerId, accept) {
        const response = await fetch(`${this.matchBaseUrl}/api/matches/${encodeURIComponent(idMatch)}/draw/respond`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ playerId, accept })
        });
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
            return { ok: false, error: payload.error || `HTTP ${response.status}` };
        }
        return { ok: true, data: payload };
    }

    async getPlayerById(idPlayer) {
        const response = await fetch(`${this.playerBaseUrl}/api/players?id=${encodeURIComponent(idPlayer)}`);
        if (response.status === 404 || !response.ok) return null;
        return response.json();
    }

    async getPlayerByUserId(idUser) {
        const response = await fetch(`${this.playerBaseUrl}/api/players?userId=${encodeURIComponent(idUser)}`);
        if (response.status === 404) {
            return null;
        }
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return response.json();
    }

    async createPlayer(idUser, nickname) {
        const response = await fetch(`${this.playerBaseUrl}/api/players`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ idUser, nickname })
        });
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return response.json();
    }

    async playBotMove(idGame, difficulty = 'MEDIUM') {
        const response = await fetch(
            `${this.gameBaseUrl}/api/games/bot-move?id=${encodeURIComponent(idGame)}&difficulty=${encodeURIComponent(difficulty)}`,
            { method: 'POST' }
        );
        const payload = await response.json().catch(() => ({}));
        if (!response.ok) {
            return { ok: false, error: payload.error || `HTTP ${response.status}` };
        }
        return { ok: true, data: payload };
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
        const response = await fetch(`${this.gameBaseUrl}/api/games?id=${encodeURIComponent(id)}`);
        if (response.status === 404) {
            return null;
        }
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return response.json();
    }

    async getFamousGames() {
        const response = await fetch(`${this.gameBaseUrl}/api/games/famous`);
        if (!response.ok) {
            return [];
        }
        return response.json();
    }

    async createGame() {
        const response = await fetch(`${this.gameBaseUrl}/api/games`, { method: 'POST' });
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return response.json();
    }

    async getInitialBoard() {
        const response = await fetch(`${this.gameBaseUrl}/api/board/initial`);
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return response.text();
    }

    async moveBoardPiece(fen, uciMove) {
        const url = `${this.gameBaseUrl}/api/board/move?board=${encodeURIComponent(fen)}&move=${encodeURIComponent(uciMove)}`;
        const response = await fetch(url);
        if (!response.ok) {
            return null;
        }
        return response.text();
    }

    async getBoardStatus(fen) {
        const url = `${this.gameBaseUrl}/api/board/status?board=${encodeURIComponent(fen)}`;
        const response = await fetch(url);
        if (!response.ok) {
            return { status: 'Playing', kingSquare: null };
        }
        return response.json();
    }

    async getAvailableMoves(fen, squareName) {
        const url = `${this.gameBaseUrl}/api/board/moves?board=${encodeURIComponent(fen)}&square=${encodeURIComponent(squareName)}`;
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        const moves = await response.json();
        return Array.isArray(moves) ? moves : [];
    }

    async playMove(id, uciMove) {
        const url = `${this.gameBaseUrl}/api/games?id=${encodeURIComponent(id)}&move=${encodeURIComponent(uciMove)}`;
        const response = await fetch(url, { method: 'PUT' });
        if (response.status === 400) {
            return { ok: false, invalid: true };
        }
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        return { ok: true, data: await response.json() };
    }

    async updatePlayerStats(playerId, outcome) {
        const url = `${this.playerBaseUrl}/api/players/stats?id=${encodeURIComponent(playerId)}&outcome=${encodeURIComponent(outcome)}`;
        const response = await fetch(url, { method: 'PUT' });
        return response.ok;
    }
}
