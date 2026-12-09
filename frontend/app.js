// Mapeo de caracteres FEN a glifos sólidos monocromos (blancas y negras diferenciadas por CSS)
const PIECE_SYMBOLS = {
    'K': '♚', 'Q': '♛', 'R': '♜', 'B': '♝', 'N': '♞', 'P': '♟',
    'k': '♚', 'q': '♛', 'r': '♜', 'b': '♝', 'n': '♞', 'p': '♟'
};

const FILES = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'];
const GAME_STORAGE_KEY = 'chess.gameId';
const AUTH_STORAGE_KEY = 'chess.authSession';

const ERROR_TRANSLATIONS = {
    'Invalid credentials': 'Usuario o contraseña incorrectos.',
    'Username and password are required': 'Introduce usuario y contraseña.',
    'Match not found': 'No se encontró ninguna sala con ese código.',
    'Match is already full or finished': 'La sala ya está llena o finalizada. Pulsa Observar para verla en vivo.',
    'You cannot join your own match': 'No puedes unirte a tu propia sala.',
    'White player id cannot be null or empty': 'Falta identificar al jugador.',
    'Empty request body': 'Petición vacía.',
    'Invalid JSON body': 'Formato de datos inválido.'
};

function translateError(msg) {
    if (!msg) return 'Ha ocurrido un error inesperado.';
    if (msg.startsWith('User already exists')) return 'Ese nombre de usuario ya está registrado.';
    return ERROR_TRANSLATIONS[msg] || msg;
}

const FAMOUS_GAMES = {
    opera: {
        title: 'Ópera de París (Morphy, 1858)',
        white: 'Paul Morphy',
        black: 'Duque de Brunswick y Conde Isouard',
        moves: ['e2e4','e7e5','g1f3','d7d6','d2d4','c8g4','d4e5','g4f3','d1f3','d6e5','f1c4','g8f6','f3b3','d8e7','b1c3','c7c6','c1g5','b7b5','c3b5','c6b5','c4b5','b8d7','e1c1','a8d8','d1d7','d8d7','h1d1','e7e6','b5d7','f6d7','b3b8','d7b8','d1d8']
    },
    legal: {
        title: 'Mate de Legal (1750)',
        white: 'Sire de Légal',
        black: 'Saint Brie',
        moves: ['e2e4','e7e5','f1c4','d7d6','g1f3','c8g4','b1c3','g7g6','f3e5','g4d1','c4f7','e8e7','c3d5']
    },
    scholar: {
        title: 'Mate del Pastor (Clásico)',
        white: 'Blancas',
        black: 'Negras',
        moves: ['e2e4','e7e5','f1c4','b8c6','d1h5','g8f6','h5f7']
    },
    fools: {
        title: 'Mate del Loco (4 jugadas)',
        white: 'Blancas',
        black: 'Negras',
        moves: ['f2f3','e7e5','g2g4','d8h4']
    }
};

class ChessGameClient {
    constructor(apiClient = new ChessApiClient()) {
        this.apiClient = apiClient;
        this.boardElement = document.getElementById('board');
        this.fenInput = document.getElementById('fen-display');
        this.turnIndicator = document.getElementById('turn-indicator');
        this.resetButton = document.getElementById('reset-btn');
        this.authScreen = document.getElementById('auth-screen');
        this.lobbyScreen = document.getElementById('lobby-screen');
        this.gameScreen = document.getElementById('game-screen');
        this.lobbyMessage = document.getElementById('lobby-message');
        this.gameOverBanner = document.getElementById('game-over-banner');
        this.gameOverTitle = document.getElementById('game-over-title');
        this.gameOverDetail = document.getElementById('game-over-detail');
        this.backToLobbyButton = document.getElementById('back-to-lobby-btn');
        this.promotionModal = document.getElementById('promotion-modal');
        this.capturedByWhite = document.getElementById('captured-by-white');
        this.capturedByBlack = document.getElementById('captured-by-black');
        this.advWhite = document.getElementById('adv-white');
        this.advBlack = document.getElementById('adv-black');
        this.topPlayerName = document.getElementById('top-player-name');
        this.bottomPlayerName = document.getElementById('bottom-player-name');
        this.timeControlSelect = document.getElementById('time-control-select');
        this.botDifficultySelect = document.getElementById('bot-difficulty-select');
        this.playBotButton = document.getElementById('play-bot-btn');
        this.matchHistoryList = document.getElementById('match-history-list');
        this.famousGameSelect = document.getElementById('famous-game-select');
        this.watchFamousButton = document.getElementById('watch-famous-btn');
        this.replayControls = document.getElementById('replay-controls');
        this.replayPrevButton = document.getElementById('replay-prev-btn');
        this.replayNextButton = document.getElementById('replay-next-btn');
        this.replayStepLabel = document.getElementById('replay-step-label');
        this.botDifficulty = null;
        this.replayFens = [];
        this.replayIndex = 0;
        this.clockWhiteEl = document.getElementById('clock-white');
        this.clockBlackEl = document.getElementById('clock-black');
        this.whiteRemainingMs = 0;
        this.blackRemainingMs = 0;
        this.clockTimer = null;
        this.lastSyncedTurnAt = null;
        this.authUsername = document.getElementById('auth-username');
        this.authNickname = document.getElementById('auth-nickname');
        this.authPassword = document.getElementById('auth-password');
        this.authUserLabel = document.getElementById('auth-user-label');
        this.topNavbar = document.getElementById('top-navbar');
        this.userAvatar = document.getElementById('user-avatar');
        this.authMessage = document.getElementById('auth-message');
        this.tabLogin = document.getElementById('tab-login');
        this.tabRegister = document.getElementById('tab-register');
        this.authSubmitButton = document.getElementById('auth-submit-btn');
        this.authMode = 'login';
        this.logoutButton = document.getElementById('logout-btn');
        this.createMatchButton = document.getElementById('create-match-btn');
        this.joinMatchButton = document.getElementById('join-match-btn');
        this.spectateMatchButton = document.getElementById('spectate-match-btn');
        this.matchCodeInput = document.getElementById('match-code-input');
        this.matchInfo = document.getElementById('match-info');
        this.leaveMatchButton = document.getElementById('leave-match-btn');

        this.playerId = null;
        this.playerNickname = null;
        this.opponentNickname = null;
        this.currentMatch = null;
        this.isSpectator = false;
        this.opponentNickname = null;
        this.botDifficulty = null;
        this.matchFinished = false;
        this.matchId = null;
        this.myColor = null;
        this.matchSyncTimer = null;
        this.gameSocket = null;
        this.matchSocket = null;
        this.gameId = null;
        this.currentFen = '';
        this.selectedSquare = null;
        this.availableMoves = new Set();
        this.gameStatus = 'Playing';
        this.checkedKingSquare = null;

        this.init();
    }

    async init() {
        this.resetButton.addEventListener('click', () => this.createNewGame());
        this.tabLogin.addEventListener('click', () => this.setAuthMode('login'));
        this.tabRegister.addEventListener('click', () => this.setAuthMode('register'));
        this.authSubmitButton.addEventListener('click', () => this.handleAuth(this.authMode));
        this.logoutButton.addEventListener('click', () => this.logout());
        this.createMatchButton.addEventListener('click', () => this.createMatchRoom());
        this.joinMatchButton.addEventListener('click', () => this.joinMatchRoom());
        this.spectateMatchButton.addEventListener('click', () => this.spectateMatchRoom());
        this.playBotButton.addEventListener('click', () => this.startBotGame());
        this.watchFamousButton.addEventListener('click', () => this.startFamousReplay());
        this.replayPrevButton.addEventListener('click', () => this.stepReplay(-1));
        this.replayNextButton.addEventListener('click', () => this.stepReplay(1));
        this.leaveMatchButton.addEventListener('click', () => this.leaveMatch());
        this.backToLobbyButton.addEventListener('click', () => this.leaveMatch());
        if (this.renderAuthState()) {
            await this.loadPlayerProfile();
        }
    }

    setAuthMode(mode) {
        this.authMode = mode;
        this.authMessage.textContent = '';
        this.tabLogin.classList.toggle('active', mode === 'login');
        this.tabRegister.classList.toggle('active', mode === 'register');
        this.authNickname.hidden = mode !== 'register';
        this.authSubmitButton.textContent = mode === 'login' ? 'Entrar' : 'Crear cuenta';
    }

    async loadPlayerProfile() {
        const raw = localStorage.getItem(AUTH_STORAGE_KEY);
        const session = raw ? JSON.parse(raw) : null;
        if (!session || !session.idUser) return;
        try {
            let player = await this.apiClient.getPlayerByUserId(session.idUser);
            if (!player) {
                const desiredNickname = session.nickname || session.username;
                player = await this.apiClient.createPlayer(session.idUser, desiredNickname);
            }
            this.playerId = player.idPlayer;
            this.playerNickname = player.nickname;
            const stats = player.stats || { wins: 0, losses: 0, draws: 0 };
            if (this.userAvatar) this.userAvatar.textContent = (player.nickname || '?')[0];
            this.authUserLabel.textContent =
                `${player.nickname} · ${stats.wins}V ${stats.losses}D ${stats.draws}E`;
            await this.loadMatchHistory(player.idPlayer);
        } catch (error) {
            console.warn('player-service no disponible:', error);
        }
    }

    async loadMatchHistory(playerId) {
        if (!this.matchHistoryList || !playerId) return;
        try {
            const matches = await this.apiClient.getMatchHistory(playerId);
            this.matchHistoryList.innerHTML = '';
            if (!matches || matches.length === 0) {
                const li = document.createElement('li');
                li.textContent = 'Aún no hay partidas finalizadas.';
                this.matchHistoryList.appendChild(li);
                return;
            }
            const names = new Map();
            for (const m of matches.slice().reverse()) {
                const isWhite = m.whitePlayerId === playerId;
                const oppId = isWhite ? m.blackPlayerId : m.whitePlayerId;
                if (oppId && !names.has(oppId)) {
                    const opp = await this.apiClient.getPlayerById(oppId);
                    names.set(oppId, opp ? opp.nickname : 'Rival');
                }
                const li = document.createElement('li');
                const myLabel = this.playerNickname || 'Tú';
                const oppLabel = names.get(oppId) || 'Rival';
                li.textContent = isWhite
                    ? `Sala ${m.code} · ${myLabel} vs ${oppLabel} · ${m.status}`
                    : `Sala ${m.code} · ${oppLabel} vs ${myLabel} · ${m.status}`;
                this.matchHistoryList.appendChild(li);
            }
        } catch (err) {
            console.warn('Error cargando historial:', err);
        }
    }

    async startFamousReplay() {
        const key = this.famousGameSelect ? this.famousGameSelect.value : 'opera';
        const famous = FAMOUS_GAMES[key] || FAMOUS_GAMES.opera;
        const game = await this.apiClient.createGame();
        this.currentMatch = null;
        this.isSpectator = false;
        this.opponentNickname = null;
        this.botDifficulty = null;
        this.matchFinished = false;
        this.matchId = 'replay';
        this.myColor = null;
        this.gameId = game.idGame;
        this.replayFrames = [{ fen: game.fen, status: game.status || 'Playing', kingSquare: game.kingSquare || null }];
        this.replayIndex = 0;
        this.replayPlayers = { white: famous.white, black: famous.black };
        for (const uci of famous.moves) {
            const res = await this.apiClient.playMove(game.idGame, uci);
            if (!res.ok) break;
            this.replayFrames.push({
                fen: res.data.fen,
                status: res.data.status || 'Playing',
                kingSquare: res.data.kingSquare || null
            });
        }
        this.gameOverBanner.hidden = true;
        this.replayControls.hidden = false;
        this.renderAuthState();
        this.matchInfo.textContent = `Reproductor · ${famous.title}`;
        this.applyReplayFrame();
    }

    stepReplay(delta) {
        const next = this.replayIndex + delta;
        if (next < 0 || next >= this.replayFrames.length) return;
        this.replayIndex = next;
        this.applyReplayFrame();
    }

    applyReplayFrame() {
        const frame = this.replayFrames[this.replayIndex];
        this.applyGameState(frame);
        this.replayStepLabel.textContent = `${this.replayIndex} / ${this.replayFrames.length - 1}`;
        const statusSuffix = frame.status === 'Checkmate' ? ' · ¡Jaque mate!' : (frame.status === 'Check' ? ' · ¡Jaque!' : '');
        this.turnIndicator.textContent = `Jugada ${this.replayIndex} de ${this.replayFrames.length - 1}${statusSuffix}`;
    }

    async startBotGame() {
        this.lobbyMessage.textContent = '';
        this.botDifficulty = this.botDifficultySelect ? this.botDifficultySelect.value : 'MEDIUM';
        const game = await this.apiClient.createGame();
        this.currentMatch = null;
        this.matchFinished = false;
        this.matchId = 'bot';
        this.myColor = 'w';
        this.gameId = game.idGame;
        this.gameOverBanner.hidden = true;
        if (this.replayControls) this.replayControls.hidden = true;
        this.replayFens = [];
        this.replayIndex = 0;
        this.renderAuthState();
        this.matchInfo.textContent = `Modo Un Jugador (${this.botDifficulty}) · Tú: Blancas`;
        this.applyGameState(game);
        this.turnIndicator.textContent = `Turno: ${this.currentTurnLabel()}`;
    }

    async createMatchRoom() {
        const playerId = this.playerId || this.getSessionUserId();
        if (!playerId) return;
        this.lobbyMessage.textContent = '';
        const timeControl = this.timeControlSelect ? this.timeControlSelect.value : 'FIVE_MINUTES';
        const result = await this.apiClient.createMatch(playerId, timeControl);
        if (!result.ok) {
            this.lobbyMessage.textContent = translateError(result.error);
            return;
        }
        this.enterMatch(result.data, 'w');
    }

    async joinMatchRoom() {
        const playerId = this.playerId || this.getSessionUserId();
        const code = this.matchCodeInput.value.trim().toUpperCase();
        if (!playerId || !code) return;
        this.lobbyMessage.textContent = '';
        const result = await this.apiClient.joinMatch(code, playerId);
        if (!result.ok) {
            this.lobbyMessage.textContent = translateError(result.error);
            return;
        }
        this.enterMatch(result.data, result.data.whitePlayerId === playerId ? 'w' : 'b');
    }

    async spectateMatchRoom() {
        const code = this.matchCodeInput.value.trim().toUpperCase();
        if (!code) return;
        this.lobbyMessage.textContent = '';
        try {
            const match = await this.apiClient.getMatch(code);
            if (!match) {
                this.lobbyMessage.textContent = 'Sala no encontrada';
                return;
            }
            this.isSpectator = true;
            await this.enterMatch(match, null);
        } catch (err) {
            this.lobbyMessage.textContent = 'Error al observar sala';
        }
    }

    getSessionUserId() {
        const raw = localStorage.getItem(AUTH_STORAGE_KEY);
        const session = raw ? JSON.parse(raw) : null;
        return session ? session.idUser : null;
    }

    async enterMatch(match, myColor) {
        this.currentMatch = match;
        this.matchFinished = false;
        this.matchId = match.idMatch;
        this.myColor = myColor;
        this.gameId = match.idGame;
        this.gameOverBanner.hidden = true;
        if (this.replayControls) this.replayControls.hidden = true;
        this.replayFens = [];
        this.replayIndex = 0;
        this.renderAuthState();
        localStorage.setItem(GAME_STORAGE_KEY, match.idGame);
        sessionStorage.setItem('chess.matchColor', myColor);
        this.leaveMatchButton.hidden = false;
        const colorLabel = myColor === 'w' ? 'Blancas' : (myColor === 'b' ? 'Negras' : 'Espectador');
        this.matchInfo.textContent = `Sala: ${match.code} (${match.status}) · Tú: ${colorLabel}`;
        const game = await this.apiClient.getGame(match.idGame);
        if (game) {
            this.applyGameState(game);
            this.turnIndicator.textContent = `Turno: ${this.currentTurnLabel()}`;
        }
        this.connectGameSocket(match.idGame);
        this.connectMatchSocket(match.idMatch, colorLabel);
        this.initClockFromMatch(match);
        this.loadOpponentName(match);

        if (this.matchSyncTimer) clearInterval(this.matchSyncTimer);
        this.matchSyncTimer = setInterval(async () => {
            if (this.currentMatch?.code) {
                const latestMatch = await this.apiClient.getMatch(this.currentMatch.code);
                if (latestMatch) {
                    this.currentMatch = latestMatch;
                    this.matchInfo.textContent = `Sala: ${latestMatch.code} (${latestMatch.status}) · Tú: ${colorLabel}`;
                    if (!this.opponentNickname) this.loadOpponentName(latestMatch);
                    if (latestMatch.clock?.lastTurnStartedAt !== this.lastSyncedTurnAt) {
                        this.syncClockFromMatch(latestMatch);
                    }
                    if (latestMatch.status === 'FINISHED' && this.clockTimer) {
                        clearInterval(this.clockTimer);
                        this.clockTimer = null;
                    }
                }
            }
            if (!this.gameId) return;
            const latest = await this.apiClient.getGame(this.gameId);
            if (latest && latest.fen !== this.currentFen) {
                this.applyGameState(latest);
                this.updateStatusMessage(true, '');
            }
        }, 2000);
    }

    connectGameSocket(idGame) {
        if (this.gameSocket) {
            this.gameSocket.onclose = null;
            this.gameSocket.close();
        }
        const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const viaGateway = window.location.port === '' || window.location.port === '80';
        const wsHost = viaGateway
            ? `${window.location.host}/api/v1/game`
            : 'localhost:7070';
        this.gameSocket = new WebSocket(`${wsProtocol}//${wsHost}/ws/games/${encodeURIComponent(idGame)}`);
        this.gameSocket.onmessage = (event) => {
            const latest = JSON.parse(event.data);
            if (latest && latest.fen !== this.currentFen) {
                this.applyGameState(latest);
                this.updateStatusMessage(true, '');
            }
        };
        this.gameSocket.onclose = () => {
            if (this.matchId && this.gameId === idGame) {
                setTimeout(() => this.connectGameSocket(idGame), 1000);
            }
        };
    }

    connectMatchSocket(idMatch, colorLabel) {
        if (this.matchSocket) {
            this.matchSocket.onclose = null;
            this.matchSocket.close();
        }
        const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const viaGateway = window.location.port === '' || window.location.port === '80';
        const wsBase = viaGateway
            ? `${window.location.host}/api/v1/match_service`
            : 'localhost:7073';
        this.matchSocket = new WebSocket(`${wsProtocol}//${wsBase}/ws/matches/${encodeURIComponent(idMatch)}`);
        this.matchSocket.onmessage = (event) => {
            const latestMatch = JSON.parse(event.data);
            if (latestMatch) {
                this.currentMatch = latestMatch;
                this.matchInfo.textContent = `Sala: ${latestMatch.code} (${latestMatch.status}) · Tú: ${colorLabel}`;
                if (!this.opponentNickname) this.loadOpponentName(latestMatch);
                this.syncClockFromMatch(latestMatch);
                if (latestMatch.status === 'FINISHED') {
                    if (this.clockTimer) {
                        clearInterval(this.clockTimer);
                        this.clockTimer = null;
                    }
                    this.loadPlayerProfile();
                }
            }
        };
    }

    async leaveMatch() {
        if (this.matchSocket) {
            this.matchSocket.onclose = null;
            this.matchSocket.close();
            this.matchSocket = null;
        }
        if (this.gameSocket) {
            this.gameSocket.close();
            this.gameSocket = null;
        }
        if (this.matchSyncTimer) {
            clearInterval(this.matchSyncTimer);
            this.matchSyncTimer = null;
        }
        if (this.clockTimer) {
            clearInterval(this.clockTimer);
            this.clockTimer = null;
        }
        this.currentMatch = null;
        this.isSpectator = false;
        this.opponentNickname = null;
        this.botDifficulty = null;
        this.matchFinished = false;
        this.matchId = null;
        this.myColor = null;
        this.gameId = null;
        this.currentFen = '';
        this.gameOverBanner.hidden = true;
        if (this.replayControls) this.replayControls.hidden = true;
        this.replayFens = [];
        this.replayIndex = 0;
        sessionStorage.removeItem('chess.matchColor');
        localStorage.removeItem(GAME_STORAGE_KEY);
        this.matchInfo.textContent = '';
        this.renderAuthState();
        await this.loadPlayerProfile();
    }

    renderAuthState() {
        const raw = localStorage.getItem(AUTH_STORAGE_KEY);
        const session = raw ? JSON.parse(raw) : null;
        if (session && session.username) {
            this.authScreen.hidden = true;
            if (this.topNavbar) this.topNavbar.hidden = false;
            const inMatch = Boolean(this.matchId);
            this.lobbyScreen.hidden = inMatch;
            this.gameScreen.hidden = !inMatch;
            if (!this.playerId) {
                if (this.userAvatar) this.userAvatar.textContent = session.username[0];
                this.authUserLabel.textContent = session.username;
            }
            return true;
        }
        this.authScreen.hidden = false;
        if (this.topNavbar) this.topNavbar.hidden = true;
        this.lobbyScreen.hidden = true;
        this.gameScreen.hidden = true;
        this.authUserLabel.textContent = '';
        return false;
    }

    async handleAuth(action) {
        const username = this.authUsername.value.trim();
        const nickname = this.authNickname ? this.authNickname.value.trim() : '';
        const password = this.authPassword.value;
        this.authMessage.textContent = '';
        try {
            const result = action === 'register'
                ? await this.apiClient.register(username, password)
                : await this.apiClient.login(username, password);
            if (!result.ok) {
                this.authMessage.textContent = translateError(result.error);
                return;
            }
            const sessionData = nickname ? { ...result.data, nickname } : result.data;
            localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(sessionData));
            this.authPassword.value = '';
            if (this.authNickname) this.authNickname.value = '';
            this.renderAuthState();
            await this.loadPlayerProfile();
        } catch (error) {
            console.error('Auth error:', error);
            this.authMessage.textContent = 'No se pudo conectar con el servicio de autenticación (7071).';
        }
    }

    logout() {
        localStorage.removeItem(AUTH_STORAGE_KEY);
        this.authMessage.textContent = '';
        this.renderAuthState();
    }

    async loadOrCreateGame() {
        const savedId = localStorage.getItem(GAME_STORAGE_KEY);
        if (savedId) {
            try {
                const data = await this.apiClient.getGame(savedId);
                if (data) {
                    this.applyGameState(data);
                    if (this.gameStatus === 'Playing') {
                        this.turnIndicator.textContent = `Turno: ${this.currentTurnLabel()}`;
                    } else if (this.isSpectator) {
            this.topPlayerName.textContent = 'Negras (En vivo)';
            this.bottomPlayerName.textContent = 'Blancas (En vivo)';
        } else {
                        this.updateStatusMessage(true, '');
                    }
                    return;
                }
            } catch (error) {
                console.error('Error loading saved game:', error);
            }
        }
        await this.createNewGame();
    }

    async createNewGame() {
        try {
            const data = await this.apiClient.createGame();
            localStorage.setItem(GAME_STORAGE_KEY, data.idGame);
            this.applyGameState(data);
            this.turnIndicator.textContent = `Turno: ${this.currentTurnLabel()}`;
        } catch (error) {
            console.error('Error creating game:', error);
            this.turnIndicator.textContent = 'Error conectando con el backend';
        }
    }

    applyGameState(data) {
        this.gameId = data.idGame;
        this.currentFen = data.fen;
        this.gameStatus = data.status || 'Playing';
        this.checkedKingSquare = (this.gameStatus === 'Check' || this.gameStatus === 'Checkmate')
            ? (data.kingSquare || null)
            : null;
        this.selectedSquare = null;
        this.availableMoves.clear();
        this.updateUi();
    }

    async fetchAvailableMoves(squareName) {
        try {
            const moves = await this.apiClient.getAvailableMoves(this.currentFen, squareName);
            this.availableMoves = new Set(moves);
            this.renderBoard();
        } catch (error) {
            console.error('Error fetching available moves:', error);
            this.availableMoves.clear();
            this.renderBoard();
        }
    }

    async makeMove(fromSquare, toSquare) {
        const piece = this.getPieceAt(fromSquare);
        const isPromotion = (piece === 'P' && toSquare[1] === '8') || (piece === 'p' && toSquare[1] === '1');
        const promotion = isPromotion ? await this.askPromotionPiece() : '';
        const uciMove = `${fromSquare}${toSquare}${promotion}`;
        try {
            const result = await this.apiClient.playMove(this.gameId, uciMove);
            if (!result.ok) {
                this.selectedSquare = null;
                this.availableMoves.clear();
                this.renderBoard();
                this.updateStatusMessage(false, uciMove);
                return;
            }
            this.applyGameState(result.data);
            this.updateStatusMessage(true, uciMove);
            if (this.currentMatch && !this.botDifficulty && this.myColor) {
                const movedSide = this.myColor === 'w' ? 'WHITE' : 'BLACK';
                this.apiClient.tickMatchClock(this.currentMatch.idMatch, movedSide).catch(() => {});
            }
            if (this.botDifficulty && !this.isGameOver()) {
                const botResult = await this.apiClient.playBotMove(this.gameId, this.botDifficulty);
                if (botResult.ok) {
                    this.applyGameState(botResult.data);
                    this.updateStatusMessage(true, 'Bot');
                }
            }
        } catch (error) {
            console.error('Error applying move:', error);
            this.turnIndicator.textContent = 'Error al enviar jugada';
        }
    }

    getPieceAt(square) {
        const matrix = this.parseFenToMatrix(this.currentFen);
        const col = FILES.indexOf(square[0]);
        const row = 8 - parseInt(square[1], 10);
        return (row >= 0 && row < 8 && col >= 0 && col < 8) ? matrix[row][col] : null;
    }

    askPromotionPiece() {
        return new Promise((resolve) => {
            this.promotionModal.hidden = false;
            const buttons = this.promotionModal.querySelectorAll('.promotion-btn');
            const onClick = (e) => {
                const chosen = e.currentTarget.dataset.piece;
                buttons.forEach(b => b.removeEventListener('click', onClick));
                this.promotionModal.hidden = true;
                resolve(chosen);
            };
            buttons.forEach(b => b.addEventListener('click', onClick));
        });
    }

    updateUi() {
        if (this.fenInput) this.fenInput.value = this.currentFen;
        this.renderCapturedPieces();
        this.renderBoard();
    }

    async loadOpponentName(match) {
        const oppId = this.myColor === 'w' ? match.blackPlayerId : match.whitePlayerId;
        if (!oppId) return;
        const opp = await this.apiClient.getPlayerById(oppId);
        if (opp && opp.nickname) {
            this.opponentNickname = opp.nickname;
            this.renderCapturedPieces();
        }
    }

    initClockFromMatch(match) {
        if (this.clockTimer) clearInterval(this.clockTimer);
        this.syncClockFromMatch(match);
        this.clockTimer = setInterval(() => this.tickClock(), 1000);
    }

    syncClockFromMatch(match) {
        if (!match) return;
        this.lastSyncedTurnAt = match.clock?.lastTurnStartedAt || null;
        this.whiteRemainingMs = match.clock ? match.clock.whiteRemainingMs : 300000;
        this.blackRemainingMs = match.clock ? match.clock.blackRemainingMs : 300000;
        if (match.status === 'PLAYING' && match.clock?.lastTurnStartedAt) {
            const elapsed = Math.max(0, Date.now() - Date.parse(match.clock.lastTurnStartedAt));
            if (this.currentTurnSide() === 'w') {
                this.whiteRemainingMs = Math.max(0, this.whiteRemainingMs - elapsed);
            } else {
                this.blackRemainingMs = Math.max(0, this.blackRemainingMs - elapsed);
            }
        }
        this.renderClocks();
    }

    tickClock() {
        if (!this.currentMatch || this.currentMatch.status !== 'PLAYING' || this.matchFinished || this.isGameOver()) return;
        const turn = this.currentTurnSide();
        if (turn === 'w') {
            this.whiteRemainingMs = Math.max(0, this.whiteRemainingMs - 1000);
        } else if (this.isSpectator) {
            this.topPlayerName.textContent = 'Negras (En vivo)';
            this.bottomPlayerName.textContent = 'Blancas (En vivo)';
        } else {
            this.blackRemainingMs = Math.max(0, this.blackRemainingMs - 1000);
        }
        this.renderClocks();
        if (this.whiteRemainingMs === 0 || this.blackRemainingMs === 0) {
            const winnerId = this.whiteRemainingMs === 0 ? this.currentMatch.blackPlayerId : this.currentMatch.whitePlayerId;
            this.turnIndicator.textContent = `¡Tiempo agotado! Ganan ${this.whiteRemainingMs === 0 ? 'Negras' : 'Blancas'}`;
            this.finishCurrentMatch(winnerId);
        }
    }

    renderClocks() {
        if (!this.clockWhiteEl || !this.clockBlackEl) return;
        const fmt = (ms) => {
            const totalSec = Math.ceil(ms / 1000);
            const m = String(Math.floor(totalSec / 60)).padStart(2, '0');
            const s = String(totalSec % 60).padStart(2, '0');
            return `${m}:${s}`;
        };
        this.clockWhiteEl.textContent = fmt(this.whiteRemainingMs);
        this.clockBlackEl.textContent = fmt(this.blackRemainingMs);
        const turn = this.currentTurnSide();
        const playing = this.currentMatch?.status === 'PLAYING' && !this.matchFinished;
        this.clockWhiteEl.classList.toggle('active', playing && turn === 'w');
        this.clockBlackEl.classList.toggle('active', playing && turn === 'b');
    }

    renderCapturedPieces() {
        if (!this.capturedByWhite || !this.capturedByBlack || !this.currentFen) return;

        const myName = this.playerNickname || 'Tú';
        if (this.botDifficulty) {
            this.topPlayerName.textContent = `Bot (${this.botDifficulty})`;
            this.bottomPlayerName.textContent = `${myName} (Blancas)`;
        } else if (this.matchId === 'replay') {
            this.topPlayerName.textContent = this.replayPlayers?.black || 'Negras';
            this.bottomPlayerName.textContent = this.replayPlayers?.white || 'Blancas';
        } else if (this.isSpectator) {
            this.topPlayerName.textContent = 'Negras (En vivo)';
            this.bottomPlayerName.textContent = 'Blancas (En vivo)';
        } else {
            const oppName = this.opponentNickname || 'Rival';
            this.topPlayerName.textContent = this.myColor === 'b' ? `${myName} (Tú)` : `${oppName} (Negras)`;
            this.bottomPlayerName.textContent = this.myColor === 'w' ? `${myName} (Tú)` : `${oppName} (Blancas)`;
        }

        // Contamos las piezas que siguen en el tablero a partir del FEN
        const counts = {};
        for (const ch of (this.currentFen.split(' ')[0] || '')) {
            if (PIECE_SYMBOLS[ch]) counts[ch] = (counts[ch] || 0) + 1;
        }

        // Orden y valor de material como en chess.com
        const order = ['p', 'n', 'b', 'r', 'q'];
        const initial = { p: 8, n: 2, b: 2, r: 2, q: 1 };
        const value = { p: 1, n: 3, b: 3, r: 5, q: 9 };

        // missing(true) = piezas blancas que faltan (las ha comido el negro)
        const missing = (white) => order.map(type => {
            const fenChar = white ? type.toUpperCase() : type;
            return { fenChar, type, n: Math.max(0, initial[type] - (counts[fenChar] || 0)) };
        });

        const fillTray = (tray, pieces, colorClass) => {
            tray.innerHTML = '';
            pieces.filter(p => p.n > 0).forEach(p => {
                const group = document.createElement('span');
                group.className = 'captured-group';
                for (let i = 0; i < p.n; i++) {
                    const span = document.createElement('span');
                    span.className = `piece ${colorClass}`;
                    span.textContent = PIECE_SYMBOLS[p.fenChar];
                    group.appendChild(span);
                }
                tray.appendChild(group);
            });
        };

        const whiteLost = missing(true);   // las ha comido el negro
        const blackLost = missing(false);  // las ha comido el blanco
        fillTray(this.capturedByBlack, whiteLost, 'white');
        fillTray(this.capturedByWhite, blackLost, 'black');

        // Ventaja de material (+N) junto al bando que va ganando
        const score = (list) => list.reduce((sum, p) => sum + p.n * value[p.type], 0);
        const diff = score(blackLost) - score(whiteLost);
        this.advWhite.textContent = diff > 0 ? `+${diff}` : '';
        this.advBlack.textContent = diff < 0 ? `+${-diff}` : '';
    }

    renderBoard() {
        this.boardElement.innerHTML = '';
        const matrix = this.parseFenToMatrix(this.currentFen);

        for (let row = 0; row < 8; row++) {
            const rank = 8 - row;
            for (let col = 0; col < 8; col++) {
                const file = FILES[col];
                const squareName = `${file}${rank}`;
                const piece = matrix[row][col];

                const squareDiv = document.createElement('div');
                const isLight = (row + col) % 2 === 0;
                squareDiv.className = `square ${isLight ? 'light' : 'dark'}`;
                squareDiv.dataset.square = squareName;

                if (this.selectedSquare === squareName) {
                    squareDiv.classList.add('selected');
                }
                if (this.availableMoves.has(squareName)) {
                    squareDiv.classList.add(piece ? 'available-capture' : 'available-move');
                }
                if (this.checkedKingSquare === squareName) {
                    squareDiv.classList.add('in-check');
                }

                if (piece) {
                    const pieceSpan = document.createElement('span');
                    const pieceColorClass = piece === piece.toUpperCase() ? 'white' : 'black';
                    pieceSpan.className = `piece ${pieceColorClass}`;
                    pieceSpan.textContent = PIECE_SYMBOLS[piece] || piece;
                    squareDiv.appendChild(pieceSpan);
                }

                if (col === 0) {
                    const rankLabel = document.createElement('span');
                    rankLabel.className = 'coord-rank';
                    rankLabel.textContent = rank;
                    squareDiv.appendChild(rankLabel);
                }

                if (row === 7) {
                    const fileLabel = document.createElement('span');
                    fileLabel.className = 'coord-file';
                    fileLabel.textContent = file;
                    squareDiv.appendChild(fileLabel);
                }

                squareDiv.addEventListener('click', () => this.onSquareClicked(squareName, piece));
                this.boardElement.appendChild(squareDiv);
            }
        }
    }

    onSquareClicked(squareName, piece) {
        if (this.isGameOver()) {
            return;
        }
        if (this.isSpectator || this.matchId === 'replay') {
            return;
        }
        if (this.myColor && this.currentTurnSide() !== this.myColor) {
            this.turnIndicator.textContent = `Esperando jugada del rival · Turno: ${this.currentTurnLabel()}`;
            return;
        }
        if (!this.selectedSquare) {
            // Primer clic: seleccionar casilla de origen si tiene pieza del turno activo
            if (piece) {
                if (!this.isCurrentTurnPiece(piece)) {
                    this.turnIndicator.textContent = `No es su turno · Turno: ${this.currentTurnLabel()}`;
                    return;
                }
                this.selectedSquare = squareName;
                this.turnIndicator.textContent = `Casilla origen: ${squareName} · Turno: ${this.currentTurnLabel()}`;
                this.renderBoard();
                this.fetchAvailableMoves(squareName);
            }
        } else if (this.isSpectator) {
            this.topPlayerName.textContent = 'Negras (En vivo)';
            this.bottomPlayerName.textContent = 'Blancas (En vivo)';
        } else {
            // Segundo clic: destino
            if (this.selectedSquare === squareName) {
                // Deseleccionar al hacer clic en la misma
                this.selectedSquare = null;
                this.availableMoves.clear();
                this.turnIndicator.textContent = `Selección cancelada · Turno: ${this.currentTurnLabel()}`;
                this.renderBoard();
            } else if (piece && this.isCurrentTurnPiece(piece)) {
                // Cambiar selección a otra pieza propia
                this.selectedSquare = squareName;
                this.turnIndicator.textContent = `Casilla origen: ${squareName} · Turno: ${this.currentTurnLabel()}`;
                this.renderBoard();
                this.fetchAvailableMoves(squareName);
            } else if (this.isSpectator) {
            this.topPlayerName.textContent = 'Negras (En vivo)';
            this.bottomPlayerName.textContent = 'Blancas (En vivo)';
        } else {
                const from = this.selectedSquare;
                const to = squareName;
                this.makeMove(from, to);
            }
        }
    }

    currentTurnSide() {
        const side = this.currentFen.split(' ')[1];
        return side === 'b' ? 'b' : 'w';
    }

    currentTurnLabel() {
        return this.currentTurnSide() === 'b' ? 'Negras' : 'Blancas';
    }

    isCurrentTurnPiece(piece) {
        const isWhitePiece = piece === piece.toUpperCase();
        return this.currentTurnSide() === 'w' ? isWhitePiece : !isWhitePiece;
    }

    isGameOver() {
        return this.gameStatus === 'Checkmate' || this.gameStatus === 'Stalemate';
    }

    updateStatusMessage(moved, uciMove) {
        if (!moved) {
            this.turnIndicator.textContent = `Movimiento inválido: ${uciMove} · Turno: ${this.currentTurnLabel()}`;
            return;
        }
        if (this.gameStatus === 'Checkmate') {
            const winnerSide = this.currentTurnSide() === 'w' ? 'Negras' : 'Blancas';
            this.turnIndicator.textContent = `¡Jaque mate! Ganan ${winnerSide}`;
            const winnerId = this.currentMatch
                ? (this.currentTurnSide() === 'w' ? this.currentMatch.blackPlayerId : this.currentMatch.whitePlayerId)
                : null;
            this.finishCurrentMatch(winnerId);
            return;
        }
        if (this.gameStatus === 'Stalemate') {
            this.turnIndicator.textContent = 'Tablas por ahogado';
            this.finishCurrentMatch(null);
            return;
        }
        if (this.gameStatus === 'Check') {
            this.turnIndicator.textContent = `¡Jaque! · Turno: ${this.currentTurnLabel()}`;
            return;
        }
        this.turnIndicator.textContent = `Movimiento realizado: ${uciMove} · Turno: ${this.currentTurnLabel()}`;
    }

    async finishCurrentMatch(winnerId) {
        if (!this.currentMatch || this.matchFinished) return;
        this.matchFinished = true;
        if (this.clockTimer) {
            clearInterval(this.clockTimer);
            this.clockTimer = null;
        }
        this.renderClocks();
        const winnerColor = this.currentTurnSide() === 'w' ? 'b' : 'w';
        if (this.isSpectator) {
            this.gameOverTitle.textContent = this.gameStatus === 'Stalemate'
                ? 'Tablas por ahogado'
                : `¡Jaque mate! Ganan ${winnerColor === 'w' ? 'Blancas' : 'Negras'}`;
            this.gameOverDetail.textContent = 'Partida finalizada.';
            this.gameOverBanner.hidden = false;
            return;
        }
        this.gameOverTitle.textContent = this.gameStatus === 'Stalemate'
            ? 'Tablas por ahogado'
            : (winnerColor === this.myColor ? '¡Has ganado!' : 'Has perdido');
        this.gameOverDetail.textContent = 'Actualizando estadísticas...';
        this.gameOverBanner.hidden = false;
        try {
            const res = await this.apiClient.finishMatch(this.currentMatch.idMatch, winnerId);
            if (res && !res.ok) {
                await new Promise(resolve => setTimeout(resolve, 400));
            }
            await this.loadPlayerProfile();
            this.gameOverDetail.textContent = this.authUserLabel.textContent;
        } catch (err) {
            console.error('Error finishing match:', err);
            await this.loadPlayerProfile();
            this.gameOverDetail.textContent = this.authUserLabel.textContent || 'Partida finalizada.';
        }
    }

    parseFenToMatrix(fen) {
        const matrix = Array.from({ length: 8 }, () => Array(8).fill(null));
        const boardPart = fen.split(' ')[0];
        const ranks = boardPart.split('/');

        for (let row = 0; row < 8; row++) {
            const rankStr = ranks[row] || '';
            let col = 0;
            for (const char of rankStr) {
                if (char >= '1' && char <= '8') {
                    col += parseInt(char, 10);
                } else {
                    matrix[row][col] = char;
                    col++;
                }
            }
        }
        return matrix;
    }
}

// Iniciar cliente al cargar la ventana
window.addEventListener('DOMContentLoaded', () => new ChessGameClient());
