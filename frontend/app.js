const PIECE_SYMBOLS = {
    'K': '♚', 'Q': '♛', 'R': '♜', 'B': '♝', 'N': '♞', 'P': '♟',
    'k': '♚', 'q': '♛', 'r': '♜', 'b': '♝', 'n': '♞', 'p': '♟'
};

const FILES = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'];
const AUTH_STORAGE_KEY = 'chess.auth.session';
const GAME_STORAGE_KEY = 'chess.game.id';

const BOT_DIFFICULTY_LABELS = {
    VERY_EASY: 'Principiante',
    EASY: 'Fácil',
    MEDIUM: 'Intermedio',
    HARD: 'Difícil',
    VERY_HARD: 'Maestro'
};

const MATCH_STATUS_LABELS = {
    WAITING: 'Esperando rival',
    PLAYING: 'En curso',
    FINISHED: 'Finalizada'
};

const ERROR_TRANSLATIONS = {
    'Invalid credentials': 'Usuario o contraseña incorrectos.',
    'User already exists': 'Ese nombre de usuario ya está registrado.',
    'Username and password are required': 'Introduce usuario y contraseña.',
    'Match not found': 'La sala no existe.',
    'Match is already full': 'La sala ya está completa (2 jugadores).',
    'Match is already full or finished': 'La sala ya está completa o finalizada.',
    'Match already finished': 'La partida ya ha finalizado.',
    'Match is already finished': 'La partida ya ha finalizado.',
    'Match is not playing': 'La partida aún no está en curso.',
    'You cannot join your own match': 'No puedes unirte a tu propia sala.',
    'Player already in match': 'Ya estás dentro de esta partida.',
    'Draw already offered': 'Ya has enviado una oferta de tablas.',
    'No pending draw offer': 'No hay ninguna oferta de tablas pendiente.',
    'Cannot respond to your own draw offer': 'Debes esperar a que responda tu rival.'
};

function translateError(msg) {
    if (!msg) return 'Ha ocurrido un error inesperado.';
    if (ERROR_TRANSLATIONS[msg]) return ERROR_TRANSLATIONS[msg];
    if (msg.startsWith('HTTP 401')) return 'Credenciales incorrectas.';
    if (msg.startsWith('HTTP 404')) return 'Recurso no encontrado.';
    if (msg.startsWith('HTTP 409')) return 'Conflicto: la acción no está permitida en este estado.';
    if (msg.startsWith('HTTP 5')) return 'Error interno del servidor. Inténtalo de nuevo.';
    return msg;
}

class ChessGameClient {
    constructor(apiClient = new ChessApiClient()) {
        this.apiClient = apiClient;
        this.boardElement = document.getElementById('board');
        this.turnIndicator = document.getElementById('turn-indicator');
        this.authScreen = document.getElementById('auth-screen');
        this.lobbyScreen = document.getElementById('lobby-screen');
        this.gameScreen = document.getElementById('game-screen');
        this.lobbyMessage = document.getElementById('lobby-message');
        this.gameOverBanner = document.getElementById('game-over-banner');
        this.gameOverTitle = document.getElementById('game-over-title');
        this.gameOverDetail = document.getElementById('game-over-detail');
        this.backToLobbyButton = document.getElementById('back-to-lobby-btn');
        this.promotionModal = document.getElementById('promotion-modal');

        // Slots de jugadores (arriba/abajo)
        this.topPlayerName = document.getElementById('top-player-name');
        this.bottomPlayerName = document.getElementById('bottom-player-name');
        this.topPlayerDot = document.getElementById('top-player-dot');
        this.bottomPlayerDot = document.getElementById('bottom-player-dot');
        this.topCapturedEl = document.getElementById('top-captured');
        this.bottomCapturedEl = document.getElementById('bottom-captured');
        this.topAdvEl = document.getElementById('top-adv');
        this.bottomAdvEl = document.getElementById('bottom-adv');
        this.topClockEl = document.getElementById('top-clock');
        this.bottomClockEl = document.getElementById('bottom-clock');

        // Controles de lobby
        this.timeControlSelect = document.getElementById('time-control-select');
        this.hostColorSelect = document.getElementById('host-color-select');
        this.botDifficultySelect = document.getElementById('bot-difficulty-select');
        this.playBotButton = document.getElementById('play-bot-btn');
        this.matchHistoryList = document.getElementById('match-history-list');
        this.famousGameSelect = document.getElementById('famous-game-select');
        this.watchFamousButton = document.getElementById('watch-famous-btn');

        // Navegación e historial de jugadas
        this.moveListEl = document.getElementById('move-list');
        this.navFirstButton = document.getElementById('nav-first-btn');
        this.navPrevButton = document.getElementById('nav-prev-btn');
        this.navNextButton = document.getElementById('nav-next-btn');
        this.navLastButton = document.getElementById('nav-last-btn');
        this.flipBoardButton = document.getElementById('flip-board-btn');
        this.replayStepLabel = document.getElementById('replay-step-label');

        // Auth & Navbar
        this.authUsername = document.getElementById('auth-username');
        this.authNickname = document.getElementById('auth-nickname');
        this.nicknameField = document.getElementById('nickname-field');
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

        // Sala activa
        this.createMatchButton = document.getElementById('create-match-btn');
        this.joinMatchButton = document.getElementById('join-match-btn');
        this.spectateMatchButton = document.getElementById('spectate-match-btn');
        this.matchCodeInput = document.getElementById('match-code-input');
        this.matchInfo = document.getElementById('match-info');
        this.copyCodeButton = document.getElementById('copy-code-btn');
        this.leaveMatchButton = document.getElementById('leave-match-btn');
        this.resignButton = document.getElementById('resign-btn');
        this.drawButton = document.getElementById('draw-btn');
        this.drawOfferBanner = document.getElementById('draw-offer-banner');
        this.acceptDrawButton = document.getElementById('accept-draw-btn');
        this.rejectDrawButton = document.getElementById('reject-draw-btn');

        // Estado
        this.boardOrientation = 'white';
        this.frames = [];
        this.viewIndex = 0;
        this.selectedSquare = null;
        this.availableMoves = new Set();

        this.whiteRemainingMs = 0;
        this.blackRemainingMs = 0;
        this.clockTimer = null;
        this.lastSyncedTurnAt = null;
        this.playerId = null;
        this.playerNickname = null;
        this.opponentNickname = null;
        this.whitePlayerNickname = null;
        this.blackPlayerNickname = null;
        this.currentMatch = null;
        this.isSpectator = false;
        this.botDifficulty = null;
        this.matchFinished = false;
        this.matchId = null;
        this.myColor = null;
        this.matchSyncTimer = null;
        this.gameSocket = null;
        this.matchSocket = null;
        this.gameId = null;
        this.currentFen = '';
        this.gameStatus = 'Playing';
        this.checkedKingSquare = null;
        this.replayPlayers = null;
        this.famousGames = [];

        this.init();
    }

    async init() {
        this.tabLogin.addEventListener('click', () => this.setAuthMode('login'));
        this.tabRegister.addEventListener('click', () => this.setAuthMode('register'));
        this.authSubmitButton.addEventListener('click', () => this.handleAuth(this.authMode));
        const submitOnEnter = (e) => {
            if (e.key === 'Enter') this.handleAuth(this.authMode);
        };
        this.authUsername.addEventListener('keydown', submitOnEnter);
        if (this.authNickname) this.authNickname.addEventListener('keydown', submitOnEnter);
        this.authPassword.addEventListener('keydown', submitOnEnter);
        this.matchCodeInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') this.joinMatchRoom();
        });
        if (this.copyCodeButton) {
            this.copyCodeButton.addEventListener('click', () => this.copyMatchCode());
        }
        this.logoutButton.addEventListener('click', () => this.logout());
        this.createMatchButton.addEventListener('click', () => this.createMatchRoom());
        this.joinMatchButton.addEventListener('click', () => this.joinMatchRoom());
        this.spectateMatchButton.addEventListener('click', () => this.spectateMatchRoom());
        this.playBotButton.addEventListener('click', () => this.startBotGame());
        this.watchFamousButton.addEventListener('click', () => this.startFamousReplay());

        this.navFirstButton.addEventListener('click', () => this.goToFrame(0));
        this.navPrevButton.addEventListener('click', () => this.goToFrame(this.viewIndex - 1));
        this.navNextButton.addEventListener('click', () => this.goToFrame(this.viewIndex + 1));
        this.navLastButton.addEventListener('click', () => this.goToFrame(this.frames.length - 1));
        this.flipBoardButton.addEventListener('click', () => this.flipBoard());
        window.addEventListener('keydown', (e) => {
            if (this.gameScreen.hidden) return;
            const tag = document.activeElement?.tagName;
            if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;
            if (e.key === 'ArrowLeft') { e.preventDefault(); this.goToFrame(this.viewIndex - 1); }
            else if (e.key === 'ArrowRight') { e.preventDefault(); this.goToFrame(this.viewIndex + 1); }
            else if (e.key === 'Home') { e.preventDefault(); this.goToFrame(0); }
            else if (e.key === 'End') { e.preventDefault(); this.goToFrame(this.frames.length - 1); }
        });

        this.leaveMatchButton.addEventListener('click', () => this.leaveMatch());
        this.backToLobbyButton.addEventListener('click', () => this.leaveMatch());
        if (this.resignButton) this.resignButton.addEventListener('click', () => this.resignMatch());
        if (this.drawButton) this.drawButton.addEventListener('click', () => this.offerDraw());
        if (this.acceptDrawButton) this.acceptDrawButton.addEventListener('click', () => this.respondDraw(true));
        if (this.rejectDrawButton) this.rejectDrawButton.addEventListener('click', () => this.respondDraw(false));

        if (this.renderAuthState()) {
            await this.loadPlayerProfile();
        }
        await this.loadFamousGames();
    }

    flipBoard() {
        this.boardOrientation = this.boardOrientation === 'white' ? 'black' : 'white';
        this.renderPlayerSlots();
        this.renderClocks();
        this.renderBoard();
    }

    setAuthMode(mode) {
        this.authMode = mode;
        this.authMessage.textContent = '';
        this.tabLogin.classList.toggle('active', mode === 'login');
        this.tabRegister.classList.toggle('active', mode === 'register');
        if (this.nicknameField) this.nicknameField.hidden = mode !== 'register';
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
            if (!this.famousGames.length) {
                await this.loadFamousGames();
            }
            await this.loadMatchHistory(player.idPlayer);
        } catch (error) {
            console.warn('player-service no disponible:', error);
        }
    }

    async loadFamousGames() {
        if (!this.famousGameSelect) return;
        try {
            const games = await this.apiClient.getFamousGames();
            if (!Array.isArray(games) || games.length === 0) return;
            this.famousGames = games;
            this.famousGameSelect.innerHTML = '';
            for (const g of games) {
                const opt = document.createElement('option');
                opt.value = g.id;
                opt.textContent = g.title;
                this.famousGameSelect.appendChild(opt);
            }
        } catch (err) {
            console.warn('Error cargando partidas famosas:', err);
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
                li.className = 'clickable';
                li.title = 'Clic para reproducir la partida';
                const myLabel = this.playerNickname || 'Tú';
                const oppLabel = names.get(oppId) || 'Rival';
                const whiteLabel = isWhite ? myLabel : oppLabel;
                const blackLabel = isWhite ? oppLabel : myLabel;
                const infoSpan = document.createElement('span');
                infoSpan.textContent = `Sala ${m.code} · ${whiteLabel} vs ${blackLabel}`;
                const badge = document.createElement('span');
                badge.className = 'history-play-badge';
                badge.textContent = 'Ver ▶';
                li.appendChild(infoSpan);
                li.appendChild(badge);
                li.addEventListener('click', () => this.replayHistoryMatch(m, whiteLabel, blackLabel));
                this.matchHistoryList.appendChild(li);
            }
        } catch (err) {
            console.warn('Error cargando historial:', err);
        }
    }

    async replayHistoryMatch(match, whiteLabel, blackLabel) {
        this.lobbyMessage.textContent = '';
        try {
            const game = await this.apiClient.getGame(match.idGame);
            const moves = game?.moves || [];
            if (!moves.length) {
                this.lobbyMessage.textContent = 'Esta partida no tiene jugadas registradas.';
                return;
            }
            await this.openReplay({
                title: `Historial · Sala ${match.code}`,
                white: whiteLabel,
                black: blackLabel,
                moves
            });
        } catch (err) {
            this.lobbyMessage.textContent = 'No se pudo cargar la partida del historial.';
        }
    }

    async startFamousReplay() {
        if (!this.famousGames.length) {
            await this.loadFamousGames();
        }
        const key = this.famousGameSelect ? this.famousGameSelect.value : '';
        const famous = this.famousGames.find(g => g.id === key) || this.famousGames[0];
        if (!famous) {
            this.lobbyMessage.textContent = 'No se pudieron cargar las partidas famosas.';
            return;
        }
        await this.openReplay(famous);
    }

    async buildReplayFrames(moves) {
        let fen = await this.apiClient.getInitialBoard();
        const initialInfo = await this.apiClient.getBoardStatus(fen);
        const frames = [{
            fen,
            uci: '',
            status: initialInfo.status || 'Playing',
            kingSquare: initialInfo.kingSquare || null,
            lastMove: null
        }];
        for (const uci of (moves || [])) {
            const nextFen = await this.apiClient.moveBoardPiece(fen, uci);
            if (!nextFen || nextFen === fen) break;
            fen = nextFen;
            const info = await this.apiClient.getBoardStatus(fen);
            frames.push({
                fen,
                uci,
                status: info.status || 'Playing',
                kingSquare: info.kingSquare || null,
                lastMove: [uci.slice(0, 2), uci.slice(2, 4)]
            });
        }
        return { idGame: null, frames };
    }

    async openReplay({ title, white, black, moves }) {
        const { frames } = await this.buildReplayFrames(moves);
        this.currentMatch = null;
        this.isSpectator = false;
        this.opponentNickname = null;
        this.whitePlayerNickname = null;
        this.blackPlayerNickname = null;
        this.botDifficulty = null;
        this.matchFinished = false;
        this.matchId = 'replay';
        this.myColor = null;
        this.boardOrientation = 'white';
        this.gameId = null;
        this.replayPlayers = { white: white || 'Blancas', black: black || 'Negras' };
        this.frames = frames;
        this.viewIndex = 0;
        this.selectedSquare = null;
        this.availableMoves.clear();
        this.gameOverBanner.hidden = true;
        if (this.promotionModal) this.promotionModal.hidden = true;
        this.renderAuthState();
        this.renderClocks();
        this.renderDrawOfferState();
        if (this.copyCodeButton) this.copyCodeButton.hidden = true;
        this.matchInfo.textContent = `Reproductor · ${title}`;
        this.goToFrame(0);
    }

    goToFrame(index) {
        if (!this.frames.length) return;
        const clamped = Math.max(0, Math.min(index, this.frames.length - 1));
        this.viewIndex = clamped;
        const frame = this.frames[clamped];
        this.currentFen = frame.fen;
        this.gameStatus = frame.status || 'Playing';
        this.checkedKingSquare = (this.gameStatus === 'Check' || this.gameStatus === 'Checkmate')
            ? (frame.kingSquare || null)
            : null;
        this.selectedSquare = null;
        this.availableMoves.clear();
        this.renderPlayerSlots();
        this.renderMoveList();
        this.renderNavBar();
        this.renderBoard();

        if (this.matchId === 'replay') {
            const statusSuffix = frame.status === 'Checkmate' ? ' · ¡Jaque mate!' : (frame.status === 'Check' ? ' · ¡Jaque!' : '');
            this.turnIndicator.textContent = `Jugada ${clamped} de ${this.frames.length - 1}${statusSuffix}`;
        } else if (!this.isViewingLive()) {
            this.turnIndicator.textContent = `Revisando jugada ${clamped} de ${this.frames.length - 1} · pulsa >| para volver`;
        } else if (this.currentMatch && this.currentMatch.status === 'WAITING') {
            this.turnIndicator.textContent = 'Esperando a que se una un rival...';
        } else {
            this.turnIndicator.textContent = `Turno: ${this.currentTurnLabel()}`;
        }
    }

    isViewingLive() {
        return this.matchId !== 'replay' && this.viewIndex === this.frames.length - 1;
    }

    async startBotGame() {
        this.lobbyMessage.textContent = '';
        this.botDifficulty = this.botDifficultySelect ? this.botDifficultySelect.value : 'MEDIUM';
        const game = await this.apiClient.createGame();
        this.currentMatch = null;
        this.isSpectator = false;
        this.matchFinished = false;
        this.matchId = 'bot';
        this.myColor = 'w';
        this.boardOrientation = 'white';
        this.gameId = game.idGame;
        this.frames = [];
        this.viewIndex = 0;
        this.selectedSquare = null;
        this.availableMoves.clear();
        this.gameOverBanner.hidden = true;
        if (this.promotionModal) this.promotionModal.hidden = true;
        this.renderAuthState();
        this.renderClocks();
        this.renderDrawOfferState();
        if (this.copyCodeButton) this.copyCodeButton.hidden = true;
        const botLabel = BOT_DIFFICULTY_LABELS[this.botDifficulty] || this.botDifficulty;
        this.matchInfo.textContent = `Bot · ${botLabel} · Tú: Blancas`;
        this.applyGameState(game);
        this.turnIndicator.textContent = `Turno: ${this.currentTurnLabel()}`;
    }

    async createMatchRoom() {
        if (!this.playerId) await this.loadPlayerProfile();
        const playerId = this.playerId || this.getSessionUserId();
        if (!playerId) return;
        this.lobbyMessage.textContent = '';
        const timeControl = this.timeControlSelect ? this.timeControlSelect.value : 'FIVE_MINUTES';
        const hostColor = this.hostColorSelect ? this.hostColorSelect.value : 'WHITE';
        const result = await this.apiClient.createMatch(playerId, timeControl, hostColor);
        if (!result.ok) {
            this.lobbyMessage.textContent = translateError(result.error);
            return;
        }
        const myColor = result.data.whitePlayerId === playerId ? 'w' : 'b';
        this.enterMatch(result.data, myColor);
    }

    async joinMatchRoom() {
        if (!this.playerId) await this.loadPlayerProfile();
        const playerId = this.playerId || this.getSessionUserId();
        const code = this.matchCodeInput.value.trim().toUpperCase();
        if (!playerId) return;
        if (!code) {
            this.lobbyMessage.textContent = 'Introduce un código de sala.';
            return;
        }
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
        if (!code) {
            this.lobbyMessage.textContent = 'Introduce un código de sala.';
            return;
        }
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
        this.boardOrientation = myColor === 'b' ? 'black' : 'white';
        this.gameId = match.idGame;
        this.frames = [];
        this.viewIndex = 0;
        this.gameOverBanner.hidden = true;
        this.renderAuthState();
        localStorage.setItem(GAME_STORAGE_KEY, match.idGame);
        sessionStorage.setItem('chess.matchColor', myColor);
        this.leaveMatchButton.hidden = false;
        const colorLabel = myColor === 'w' ? 'Blancas' : (myColor === 'b' ? 'Negras' : 'Espectador');
        this.updateMatchInfoLabel(match, colorLabel);
        if (this.copyCodeButton) {
            this.copyCodeButton.hidden = false;
            this.copyCodeButton.textContent = 'Copiar código';
        }
        const game = await this.apiClient.getGame(match.idGame);
        if (game) {
            if (Array.isArray(game.moves) && game.moves.length > 0) {
                const rebuilt = await this.buildReplayFrames(game.moves);
                this.frames = rebuilt.frames;
                this.viewIndex = this.frames.length - 1;
            }
            this.applyGameState(game);
            this.turnIndicator.textContent = match.status === 'WAITING'
                ? 'Esperando a que se una un rival...'
                : `Turno: ${this.currentTurnLabel()}`;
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
                    const prevStatus = this.currentMatch?.status;
                    const hadDrawOffer = Boolean(this.currentMatch?.drawOfferedBy);
                    this.currentMatch = latestMatch;
                    this.updateMatchInfoLabel(latestMatch, colorLabel);
                    if (prevStatus === 'WAITING' && latestMatch.status === 'PLAYING') {
                        this.turnIndicator.textContent = `¡Rival conectado! Turno: ${this.currentTurnLabel()}`;
                    }
                    if (!this.opponentNickname) this.loadOpponentName(latestMatch);
                    if (latestMatch.clock?.lastTurnStartedAt !== this.lastSyncedTurnAt) {
                        this.syncClockFromMatch(latestMatch);
                    }
                    this.handleRemoteMatchFinished(latestMatch, hadDrawOffer);
                    this.renderDrawOfferState();
                }
            }
            if (!this.gameId) return;
            const latest = await this.apiClient.getGame(this.gameId);
            const lastFen = this.frames.length ? this.frames[this.frames.length - 1].fen : '';
            if (latest && latest.fen !== lastFen) {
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
            const lastFen = this.frames.length ? this.frames[this.frames.length - 1].fen : '';
            if (latest && latest.fen !== lastFen) {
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
                const prevStatus = this.currentMatch?.status;
                const hadDrawOffer = Boolean(this.currentMatch?.drawOfferedBy);
                this.currentMatch = latestMatch;
                this.updateMatchInfoLabel(latestMatch, colorLabel);
                if (prevStatus === 'WAITING' && latestMatch.status === 'PLAYING') {
                    this.turnIndicator.textContent = `¡Rival conectado! Turno: ${this.currentTurnLabel()}`;
                }
                if (!this.opponentNickname) this.loadOpponentName(latestMatch);
                this.syncClockFromMatch(latestMatch);
                this.handleRemoteMatchFinished(latestMatch, hadDrawOffer);
                this.renderDrawOfferState();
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
        this.whitePlayerNickname = null;
        this.blackPlayerNickname = null;
        this.botDifficulty = null;
        this.matchFinished = false;
        this.matchId = null;
        this.myColor = null;
        this.gameId = null;
        this.currentFen = '';
        this.frames = [];
        this.viewIndex = 0;
        this.selectedSquare = null;
        this.availableMoves.clear();
        this.gameOverBanner.hidden = true;
        if (this.drawOfferBanner) this.drawOfferBanner.hidden = true;
        if (this.drawButton) this.drawButton.hidden = true;
        if (this.resignButton) this.resignButton.hidden = true;
        if (this.copyCodeButton) this.copyCodeButton.hidden = true;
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
            this.authMessage.textContent = 'No se pudo conectar con el servidor. Inténtalo de nuevo.';
        }
    }

    updateMatchInfoLabel(match, colorLabel) {
        if (!match || !this.matchInfo) return;
        const statusLabel = MATCH_STATUS_LABELS[match.status] || match.status;
        this.matchInfo.textContent = `Sala ${match.code} · ${statusLabel} · Tú: ${colorLabel}`;
    }

    async copyMatchCode() {
        const code = this.currentMatch?.code;
        if (!code || !this.copyCodeButton) return;
        try {
            await navigator.clipboard.writeText(code);
            this.copyCodeButton.textContent = '¡Copiado!';
            setTimeout(() => {
                if (this.copyCodeButton) this.copyCodeButton.textContent = 'Copiar código';
            }, 1500);
        } catch {
            this.turnIndicator.textContent = `Código de sala: ${code}`;
        }
    }

    logout() {
        localStorage.removeItem(AUTH_STORAGE_KEY);
        this.playerId = null;
        this.playerNickname = null;
        this.authMessage.textContent = '';
        this.renderAuthState();
    }

    async createNewGame() {
        try {
            const data = await this.apiClient.createGame();
            localStorage.setItem(GAME_STORAGE_KEY, data.idGame);
            this.frames = [];
            this.applyGameState(data);
            this.turnIndicator.textContent = `Turno: ${this.currentTurnLabel()}`;
        } catch (error) {
            console.error('Error creating game:', error);
            this.turnIndicator.textContent = 'Error conectando con el backend';
        }
    }

    applyGameState(data, uciMove = null, lastMovePair = null) {
        this.gameId = data.idGame || this.gameId;
        const incomingStatus = data.status || 'Playing';
        const incomingKingSquare = (incomingStatus === 'Check' || incomingStatus === 'Checkmate')
            ? (data.kingSquare || null)
            : null;

        let wasAtLive = true;
        if (this.matchId !== 'replay') {
            const lastFrame = this.frames[this.frames.length - 1];
            wasAtLive = this.frames.length === 0 || this.viewIndex === this.frames.length - 1;
            if (!lastFrame || lastFrame.fen !== data.fen) {
                let resolvedUci = uciMove;
                let resolvedPair = lastMovePair;
                if (lastFrame && (!resolvedUci || !resolvedPair)) {
                    const inferred = this.inferMoveFromFens(lastFrame.fen, data.fen);
                    if (inferred) {
                        resolvedUci = resolvedUci || inferred.label;
                        resolvedPair = resolvedPair || inferred.pair;
                    }
                }
                this.frames.push({
                    fen: data.fen,
                    uci: resolvedUci || (lastFrame ? '···' : ''),
                    status: incomingStatus,
                    kingSquare: incomingKingSquare,
                    lastMove: resolvedPair
                });
            }
            if (wasAtLive) {
                this.viewIndex = this.frames.length - 1;
            }
        }

        const activeFrame = this.frames[this.viewIndex];
        this.currentFen = activeFrame ? activeFrame.fen : data.fen;
        this.gameStatus = activeFrame ? activeFrame.status : incomingStatus;
        this.checkedKingSquare = activeFrame ? activeFrame.kingSquare : incomingKingSquare;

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

    canCurrentUserMove() {
        if (this.isGameOver() || this.isSpectator || this.matchId === 'replay' || !this.isViewingLive()) {
            return false;
        }
        if (this.currentMatch && this.currentMatch.status !== 'PLAYING') {
            return false;
        }
        if (this.myColor && this.currentTurnSide() !== this.myColor) {
            return false;
        }
        return true;
    }

    async makeMove(fromSquare, toSquare) {
        if (!this.canCurrentUserMove()) {
            this.renderBoard();
            return;
        }
        const piece = this.getPieceAt(fromSquare);
        const isPromotion = (piece === 'P' && toSquare[1] === '8') || (piece === 'p' && toSquare[1] === '1');
        const promotion = isPromotion ? await this.askPromotionPiece() : '';
        const uciMove = `${fromSquare}${toSquare}${promotion}`;
        try {
            const result = await this.apiClient.playMove(this.gameId, uciMove);
            if (!result.ok) {
                this.renderBoard();
                this.updateStatusMessage(false, uciMove);
                return;
            }
            this.applyGameState(result.data, uciMove, [fromSquare, toSquare]);
            this.updateStatusMessage(true, uciMove);
            if (this.currentMatch && !this.botDifficulty && this.myColor) {
                const movedSide = this.myColor === 'w' ? 'WHITE' : 'BLACK';
                this.apiClient.tickMatchClock(this.currentMatch.idMatch, movedSide).catch(() => {});
            }
            if (this.botDifficulty && !this.isGameOver()) {
                const botResult = await this.apiClient.playBotMove(this.gameId, this.botDifficulty);
                if (botResult.ok) {
                    const botMoves = botResult.data.moves;
                    const botUci = (Array.isArray(botMoves) && botMoves.length) ? botMoves[botMoves.length - 1] : null;
                    const botPair = botUci && botUci.length >= 4
                        ? [botUci.slice(0, 2), botUci.slice(2, 4)]
                        : null;
                    this.applyGameState(botResult.data, botUci, botPair);
                    this.updateStatusMessage(true, botUci || 'Bot');
                }
            }
        } catch (error) {
            console.error('Error applying move:', error);
            this.turnIndicator.textContent = 'Error al enviar jugada';
            this.renderBoard();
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

    async resignMatch() {
        const playerId = this.playerId || this.getSessionUserId();
        if (this.matchFinished || !playerId) return;
        if (!this.currentMatch && this.botDifficulty) {
            if (!window.confirm('¿Seguro que quieres rendirte contra el Bot? Perderás la partida.')) return;
            this.matchFinished = true;
            this.renderDrawOfferState();
            this.turnIndicator.textContent = 'Te has rendido';
            this.gameOverTitle.textContent = 'Has perdido por rendición';
            this.gameOverDetail.textContent = 'Actualizando estadísticas...';
            this.gameOverBanner.hidden = false;
            await this.recordBotStats('LOSS');
            return;
        }
        if (!this.currentMatch) return;
        if (!window.confirm('¿Seguro que quieres rendirte? Perderás la partida.')) return;
        const opponentId = this.myColor === 'w'
            ? this.currentMatch.blackPlayerId
            : this.currentMatch.whitePlayerId;
        this.matchFinished = true;
        if (this.clockTimer) {
            clearInterval(this.clockTimer);
            this.clockTimer = null;
        }
        this.renderClocks();
        this.turnIndicator.textContent = 'Te has rendido';
        this.gameOverTitle.textContent = 'Has perdido por rendición';
        this.gameOverDetail.textContent = 'Actualizando estadísticas...';
        this.gameOverBanner.hidden = false;
        this.renderDrawOfferState();
        try {
            await this.apiClient.finishMatch(this.currentMatch.idMatch, opponentId);
            await this.loadPlayerProfile();
            this.gameOverDetail.textContent = this.authUserLabel.textContent || 'Partida finalizada.';
        } catch (err) {
            console.error('Error resigning match:', err);
            this.gameOverDetail.textContent = 'Partida finalizada.';
        }
    }

    async offerDraw() {
        const playerId = this.playerId || this.getSessionUserId();
        if (!this.currentMatch || !playerId) return;
        const result = await this.apiClient.offerDraw(this.currentMatch.idMatch, playerId);
        if (!result.ok) {
            this.turnIndicator.textContent = translateError(result.error);
            return;
        }
        this.currentMatch = result.data;
        this.turnIndicator.textContent = 'Oferta de tablas enviada al rival';
        this.renderDrawOfferState();
    }

    async respondDraw(accept) {
        const playerId = this.playerId || this.getSessionUserId();
        if (!this.currentMatch || !playerId) return;
        const result = await this.apiClient.respondDraw(this.currentMatch.idMatch, playerId, accept);
        if (!result.ok) {
            this.turnIndicator.textContent = translateError(result.error);
            return;
        }
        this.currentMatch = result.data;
        if (accept) {
            this.handleRemoteMatchFinished(result.data, true);
        } else {
            this.turnIndicator.textContent = `Tablas rechazadas · Turno: ${this.currentTurnLabel()}`;
        }
        this.renderDrawOfferState();
    }

    handleRemoteMatchFinished(latestMatch, wasDrawOffer = false) {
        if (!latestMatch || latestMatch.status !== 'FINISHED') return;
        if (this.clockTimer) {
            clearInterval(this.clockTimer);
            this.clockTimer = null;
        }
        this.renderClocks();
        if (!this.matchFinished) {
            this.matchFinished = true;
            if (!this.isGameOver()) {
                if (wasDrawOffer) {
                    this.turnIndicator.textContent = 'Tablas acordadas';
                    this.gameOverTitle.textContent = 'Tablas acordadas';
                    this.gameOverDetail.textContent = 'Ambos jugadores han pactado tablas.';
                } else if (this.isSpectator) {
                    this.turnIndicator.textContent = 'Partida finalizada';
                    this.gameOverTitle.textContent = 'Partida finalizada';
                    this.gameOverDetail.textContent = 'Un jugador se ha rendido o se agotó el tiempo.';
                } else {
                    this.turnIndicator.textContent = '¡Tu rival se ha rendido!';
                    this.gameOverTitle.textContent = '¡Has ganado!';
                    this.gameOverDetail.textContent = 'Tu rival se ha rendido.';
                }
                this.gameOverBanner.hidden = false;
            }
            this.loadPlayerProfile();
        }
    }

    renderDrawOfferState() {
        if (!this.drawButton || !this.drawOfferBanner) return;
        const playerId = this.playerId || this.getSessionUserId();
        const canDraw = Boolean(
            this.currentMatch &&
            this.currentMatch.status === 'PLAYING' &&
            !this.isSpectator &&
            !this.botDifficulty &&
            !this.matchFinished
        );
        const canResign = Boolean(
            !this.isSpectator &&
            !this.matchFinished &&
            !this.isGameOver() &&
            (this.botDifficulty || (this.currentMatch && this.currentMatch.status === 'PLAYING'))
        );
        if (this.resignButton) {
            this.resignButton.hidden = !canResign;
        }
        if (!canDraw) {
            this.drawButton.hidden = true;
            this.drawOfferBanner.hidden = true;
            return;
        }
        const offeredBy = this.currentMatch.drawOfferedBy;
        if (offeredBy && offeredBy === playerId) {
            this.drawButton.hidden = false;
            this.drawButton.disabled = true;
            this.drawButton.textContent = 'Tablas ofrecidas...';
            this.drawOfferBanner.hidden = true;
        } else if (offeredBy && offeredBy !== playerId) {
            this.drawButton.hidden = true;
            this.drawOfferBanner.hidden = false;
        } else {
            this.drawButton.hidden = false;
            this.drawButton.disabled = false;
            this.drawButton.textContent = '½ Tablas';
            this.drawOfferBanner.hidden = true;
        }
    }

    updateUi() {
        this.renderPlayerSlots();
        this.renderMoveList();
        this.renderNavBar();
        this.renderDrawOfferState();
        this.renderBoard();
    }

    renderNavBar() {
        const maxIdx = Math.max(0, this.frames.length - 1);
        if (this.replayStepLabel) {
            this.replayStepLabel.textContent = `${this.viewIndex} / ${maxIdx}`;
        }
        if (this.navFirstButton) this.navFirstButton.disabled = this.viewIndex <= 0;
        if (this.navPrevButton) this.navPrevButton.disabled = this.viewIndex <= 0;
        if (this.navNextButton) this.navNextButton.disabled = this.viewIndex >= maxIdx;
        if (this.navLastButton) this.navLastButton.disabled = this.viewIndex >= maxIdx;
    }

    renderMoveList() {
        if (!this.moveListEl) return;
        this.moveListEl.innerHTML = '';
        const plies = this.frames.slice(1);
        if (plies.length === 0) {
            const empty = document.createElement('div');
            empty.className = 'move-empty';
            empty.textContent = 'Sin movimientos todavía';
            this.moveListEl.appendChild(empty);
            return;
        }
        for (let i = 0; i < plies.length; i += 2) {
            const moveNum = Math.floor(i / 2) + 1;
            const row = document.createElement('div');
            row.className = 'move-row';

            const numEl = document.createElement('span');
            numEl.className = 'move-num';
            numEl.textContent = `${moveNum}.`;
            row.appendChild(numEl);

            const whiteCell = document.createElement('span');
            whiteCell.className = `move-cell${this.viewIndex === i + 1 ? ' active' : ''}`;
            whiteCell.textContent = plies[i].uci || '···';
            whiteCell.addEventListener('click', () => this.goToFrame(i + 1));
            row.appendChild(whiteCell);

            const blackCell = document.createElement('span');
            if (plies[i + 1]) {
                blackCell.className = `move-cell${this.viewIndex === i + 2 ? ' active' : ''}`;
                blackCell.textContent = plies[i + 1].uci || '···';
                blackCell.addEventListener('click', () => this.goToFrame(i + 2));
            } else {
                blackCell.className = 'move-cell';
                blackCell.textContent = '';
            }
            row.appendChild(blackCell);

            this.moveListEl.appendChild(row);
        }
        if (this.viewIndex <= 0) {
            this.moveListEl.scrollTop = 0;
        } else {
            const activeCell = this.moveListEl.querySelector('.move-cell.active');
            if (activeCell) {
                activeCell.scrollIntoView({ block: 'nearest' });
            }
        }
    }

    async loadOpponentName(match) {
        if (!match) return;
        const [whitePlayer, blackPlayer] = await Promise.all([
            match.whitePlayerId ? this.apiClient.getPlayerById(match.whitePlayerId) : null,
            match.blackPlayerId ? this.apiClient.getPlayerById(match.blackPlayerId) : null
        ]);
        if (whitePlayer?.nickname) this.whitePlayerNickname = whitePlayer.nickname;
        if (blackPlayer?.nickname) this.blackPlayerNickname = blackPlayer.nickname;
        if (this.myColor === 'w' && this.blackPlayerNickname) {
            this.opponentNickname = this.blackPlayerNickname;
        } else if (this.myColor === 'b' && this.whitePlayerNickname) {
            this.opponentNickname = this.whitePlayerNickname;
        }
        this.renderPlayerSlots();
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
        } else {
            this.blackRemainingMs = Math.max(0, this.blackRemainingMs - 1000);
        }
        this.renderClocks();
        if (this.whiteRemainingMs === 0 || this.blackRemainingMs === 0) {
            const winnerId = this.whiteRemainingMs === 0 ? this.currentMatch.blackPlayerId : this.currentMatch.whitePlayerId;
            this.turnIndicator.textContent = `¡Tiempo agotado! Ganan ${this.whiteRemainingMs === 0 ? 'Negras' : 'Blancas'}`;
            this.finishCurrentMatch(winnerId, true);
        }
    }

    renderClocks() {
        if (!this.topClockEl || !this.bottomClockEl) return;
        if (!this.currentMatch) {
            this.topClockEl.textContent = '--:--';
            this.bottomClockEl.textContent = '--:--';
            this.topClockEl.classList.remove('active');
            this.bottomClockEl.classList.remove('active');
            return;
        }
        const fmt = (ms) => {
            const totalSec = Math.ceil(ms / 1000);
            const m = String(Math.floor(totalSec / 60)).padStart(2, '0');
            const s = String(totalSec % 60).padStart(2, '0');
            return `${m}:${s}`;
        };
        const turn = this.currentTurnSide();
        const playing = this.currentMatch?.status === 'PLAYING' && !this.matchFinished;
        const whiteOnBottom = this.boardOrientation === 'white';

        this.bottomClockEl.textContent = fmt(whiteOnBottom ? this.whiteRemainingMs : this.blackRemainingMs);
        this.topClockEl.textContent = fmt(whiteOnBottom ? this.blackRemainingMs : this.whiteRemainingMs);
        this.bottomClockEl.classList.toggle('active', playing && turn === (whiteOnBottom ? 'w' : 'b'));
        this.topClockEl.classList.toggle('active', playing && turn === (whiteOnBottom ? 'b' : 'w'));
    }

    renderPlayerSlots() {
        if (!this.currentFen) return;
        const myName = this.playerNickname || 'Tú';
        let whiteLabel = 'Blancas';
        let blackLabel = 'Negras';

        if (this.botDifficulty) {
            whiteLabel = `${myName} (Blancas)`;
            const botLabel = BOT_DIFFICULTY_LABELS[this.botDifficulty] || this.botDifficulty;
            blackLabel = `Bot · ${botLabel}`;
        } else if (this.matchId === 'replay') {
            whiteLabel = this.replayPlayers?.white || 'Blancas';
            blackLabel = this.replayPlayers?.black || 'Negras';
        } else if (this.isSpectator) {
            whiteLabel = this.whitePlayerNickname ? `${this.whitePlayerNickname} (Blancas)` : 'Blancas (En vivo)';
            blackLabel = this.blackPlayerNickname ? `${this.blackPlayerNickname} (Negras)` : 'Negras (En vivo)';
        } else {
            const oppName = this.opponentNickname || 'Rival';
            whiteLabel = this.myColor === 'w' ? `${myName} (Tú)` : `${oppName} (Blancas)`;
            blackLabel = this.myColor === 'b' ? `${myName} (Tú)` : `${oppName} (Negras)`;
        }

        const whiteOnBottom = this.boardOrientation === 'white';
        this.bottomPlayerName.textContent = whiteOnBottom ? whiteLabel : blackLabel;
        this.topPlayerName.textContent = whiteOnBottom ? blackLabel : whiteLabel;
        if (this.bottomPlayerDot) {
            this.bottomPlayerDot.className = `color-dot ${whiteOnBottom ? 'dot-white' : 'dot-black'}`;
        }
        if (this.topPlayerDot) {
            this.topPlayerDot.className = `color-dot ${whiteOnBottom ? 'dot-black' : 'dot-white'}`;
        }

        const counts = {};
        for (const ch of (this.currentFen.split(' ')[0] || '')) {
            if (PIECE_SYMBOLS[ch]) counts[ch] = (counts[ch] || 0) + 1;
        }
        const order = ['p', 'n', 'b', 'r', 'q'];
        const initial = { p: 8, n: 2, b: 2, r: 2, q: 1 };
        const value = { p: 1, n: 3, b: 3, r: 5, q: 9 };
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

        const whiteLost = missing(true);
        const blackLost = missing(false);
        const score = (list) => list.reduce((sum, p) => sum + p.n * value[p.type], 0);
        const diff = score(blackLost) - score(whiteLost);

        if (whiteOnBottom) {
            fillTray(this.bottomCapturedEl, blackLost, 'black');
            fillTray(this.topCapturedEl, whiteLost, 'white');
            this.bottomAdvEl.textContent = diff > 0 ? `+${diff}` : '';
            this.topAdvEl.textContent = diff < 0 ? `+${-diff}` : '';
        } else {
            fillTray(this.bottomCapturedEl, whiteLost, 'white');
            fillTray(this.topCapturedEl, blackLost, 'black');
            this.bottomAdvEl.textContent = diff < 0 ? `+${-diff}` : '';
            this.topAdvEl.textContent = diff > 0 ? `+${diff}` : '';
        }
    }

    renderBoard() {
        if (!this.currentFen) return;
        this.boardElement.innerHTML = '';
        const matrix = this.parseFenToMatrix(this.currentFen);
        const frame = this.frames[this.viewIndex];
        const lastMoveSet = new Set(frame?.lastMove || []);
        const whiteOnBottom = this.boardOrientation === 'white';

        const rowIndices = whiteOnBottom ? [0, 1, 2, 3, 4, 5, 6, 7] : [7, 6, 5, 4, 3, 2, 1, 0];
        const colIndices = whiteOnBottom ? [0, 1, 2, 3, 4, 5, 6, 7] : [7, 6, 5, 4, 3, 2, 1, 0];

        rowIndices.forEach((row, visualRow) => {
            const rank = 8 - row;
            colIndices.forEach((col, visualCol) => {
                const file = FILES[col];
                const squareName = `${file}${rank}`;
                const piece = matrix[row][col];

                const squareDiv = document.createElement('div');
                const isLight = (row + col) % 2 === 0;
                squareDiv.className = `square ${isLight ? 'light' : 'dark'}`;
                squareDiv.dataset.square = squareName;

                if (lastMoveSet.has(squareName)) {
                    squareDiv.classList.add('last-move');
                }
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

                if (visualCol === 0) {
                    const rankLabel = document.createElement('span');
                    rankLabel.className = 'coord-rank';
                    rankLabel.textContent = rank;
                    squareDiv.appendChild(rankLabel);
                }

                if (visualRow === 7) {
                    const fileLabel = document.createElement('span');
                    fileLabel.className = 'coord-file';
                    fileLabel.textContent = file;
                    squareDiv.appendChild(fileLabel);
                }

                squareDiv.addEventListener('click', () => this.onSquareClicked(squareName, piece));
                this.boardElement.appendChild(squareDiv);
            });
        });
    }

    onSquareClicked(squareName, piece) {
        if (this.currentMatch && this.currentMatch.status === 'WAITING') {
            this.turnIndicator.textContent = 'Esperando a que se una un rival...';
            return;
        }
        if (!this.canCurrentUserMove()) {
            return;
        }
        if (!this.selectedSquare) {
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
        } else if (this.selectedSquare === squareName) {
            this.selectedSquare = null;
            this.availableMoves.clear();
            this.turnIndicator.textContent = `Selección cancelada · Turno: ${this.currentTurnLabel()}`;
            this.renderBoard();
        } else if (piece && this.isCurrentTurnPiece(piece)) {
            this.selectedSquare = squareName;
            this.turnIndicator.textContent = `Casilla origen: ${squareName} · Turno: ${this.currentTurnLabel()}`;
            this.renderBoard();
            this.fetchAvailableMoves(squareName);
        } else {
            const from = this.selectedSquare;
            this.selectedSquare = null;
            this.availableMoves.clear();
            this.makeMove(from, squareName);
        }
    }

    isCurrentTurnPiece(piece) {
        const isWhitePiece = piece === piece.toUpperCase();
        return this.currentTurnSide() === 'w' ? isWhitePiece : !isWhitePiece;
    }

    liveFrame() {
        return this.frames.length ? this.frames[this.frames.length - 1] : null;
    }

    currentTurnSide() {
        const fen = (this.matchId !== 'replay' && this.liveFrame()) ? this.liveFrame().fen : this.currentFen;
        const side = (fen || '').split(' ')[1];
        return side === 'b' ? 'b' : 'w';
    }

    currentTurnLabel() {
        return this.currentTurnSide() === 'b' ? 'Negras' : 'Blancas';
    }

    isGameOver() {
        const status = (this.matchId !== 'replay' && this.liveFrame()) ? this.liveFrame().status : this.gameStatus;
        return status === 'Checkmate' || status === 'Stalemate' || status === 'FiftyMoveDraw';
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
        if (this.gameStatus === 'FiftyMoveDraw') {
            this.turnIndicator.textContent = 'Tablas por regla de los 50 movimientos';
            this.finishCurrentMatch(null);
            return;
        }
        if (this.gameStatus === 'Check') {
            this.turnIndicator.textContent = `¡Jaque! · Turno: ${this.currentTurnLabel()}`;
            return;
        }
        this.turnIndicator.textContent = uciMove
            ? `Jugada: ${uciMove} · Turno: ${this.currentTurnLabel()}`
            : `Turno: ${this.currentTurnLabel()}`;
    }

    async finishCurrentMatch(winnerId, isTimeout = false) {
        if (this.matchFinished) return;
        if (!this.currentMatch) {
            if (this.botDifficulty) {
                this.matchFinished = true;
                const winnerColor = this.currentTurnSide() === 'w' ? 'b' : 'w';
                const isDraw = this.gameStatus === 'Stalemate' || this.gameStatus === 'FiftyMoveDraw';
                this.gameOverTitle.textContent = isDraw
                    ? 'Tablas'
                    : (winnerColor === 'w' ? '¡Has ganado al Bot!' : 'Ha ganado el Bot');
                const botLabel = BOT_DIFFICULTY_LABELS[this.botDifficulty] || this.botDifficulty;
                this.gameOverDetail.textContent = `Nivel: ${botLabel} · Actualizando estadísticas...`;
                this.gameOverBanner.hidden = false;
                const outcome = isDraw ? 'DRAW' : (winnerColor === 'w' ? 'WIN' : 'LOSS');
                await this.recordBotStats(outcome, `Nivel: ${botLabel}`);
            }
            return;
        }
        this.matchFinished = true;
        if (this.clockTimer) {
            clearInterval(this.clockTimer);
            this.clockTimer = null;
        }
        this.renderClocks();
        const winnerColor = this.currentTurnSide() === 'w' ? 'b' : 'w';
        const drawTitle = this.gameStatus === 'FiftyMoveDraw'
            ? 'Tablas por 50 movimientos'
            : (this.gameStatus === 'Stalemate' ? 'Tablas por ahogado' : null);
        if (this.isSpectator) {
            const timeoutWinner = winnerId === this.currentMatch.whitePlayerId ? 'Blancas' : 'Negras';
            this.gameOverTitle.textContent = drawTitle
                || (isTimeout
                    ? `¡Tiempo agotado! Ganan ${timeoutWinner}`
                    : `¡Jaque mate! Ganan ${winnerColor === 'w' ? 'Blancas' : 'Negras'}`);
            this.gameOverDetail.textContent = 'Partida finalizada.';
            this.gameOverBanner.hidden = false;
            return;
        }
        const localPlayerId = this.playerId || this.getSessionUserId();
        this.gameOverTitle.textContent = drawTitle
            || (isTimeout
                ? (winnerId === localPlayerId ? '¡Has ganado por tiempo!' : 'Has perdido por tiempo')
                : (winnerColor === this.myColor ? '¡Has ganado!' : 'Has perdido'));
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

    async recordBotStats(outcome, prefix = '') {
        const playerId = this.playerId || this.getSessionUserId();
        if (!playerId) return;
        try {
            await this.apiClient.updatePlayerStats(playerId, outcome);
            await this.loadPlayerProfile();
            this.gameOverDetail.textContent = prefix
                ? `${prefix} · ${this.authUserLabel.textContent || ''}`
                : (this.authUserLabel.textContent || 'Partida finalizada.');
        } catch (err) {
            console.error('Error updating bot stats:', err);
            this.gameOverDetail.textContent = prefix || 'Partida finalizada.';
        }
    }

    inferMoveFromFens(prevFen, nextFen) {
        if (!prevFen || !nextFen) return null;
        const prev = this.parseFenToMatrix(prevFen);
        const next = this.parseFenToMatrix(nextFen);
        const whiteMoved = prevFen.split(' ')[1] === 'w';
        const emptied = [];
        const changedTo = [];

        for (let r = 0; r < 8; r++) {
            for (let c = 0; c < 8; c++) {
                const sq = `${FILES[c]}${8 - r}`;
                if (prev[r][c] && !next[r][c]) {
                    emptied.push({ sq, piece: prev[r][c] });
                } else if (next[r][c] && prev[r][c] !== next[r][c]) {
                    changedTo.push({ sq, piece: next[r][c] });
                }
            }
        }

        const emptiedSet = new Set(emptied.map(e => e.sq));
        const toSet = new Set(changedTo.map(e => e.sq));
        if (emptiedSet.has('e1') && toSet.has('g1')) return { label: 'O-O', pair: ['e1', 'g1'] };
        if (emptiedSet.has('e1') && toSet.has('c1')) return { label: 'O-O-O', pair: ['e1', 'c1'] };
        if (emptiedSet.has('e8') && toSet.has('g8')) return { label: 'O-O', pair: ['e8', 'g8'] };
        if (emptiedSet.has('e8') && toSet.has('c8')) return { label: 'O-O-O', pair: ['e8', 'c8'] };

        if (changedTo.length !== 1 || emptied.length === 0) return null;
        const toSq = changedTo[0].sq;
        const isMoverPiece = (p) => whiteMoved ? p === p.toUpperCase() : p === p.toLowerCase();
        const origin = emptied.find(e => isMoverPiece(e.piece)) || emptied[0];
        return { label: `${origin.sq}${toSq}`, pair: [origin.sq, toSq] };
    }

    parseFenToMatrix(fen) {
        const matrix = Array.from({ length: 8 }, () => Array(8).fill(null));
        const boardPart = (fen || '').split(' ')[0];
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

window.addEventListener('DOMContentLoaded', () => new ChessGameClient());
