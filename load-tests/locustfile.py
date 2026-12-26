import uuid
from locust import HttpUser, task, between


class ChessUser(HttpUser):
    wait_time = between(0.5, 2.0)

    def on_start(self):
        self.via_gateway = not self.host.rstrip("/").endswith(":7070")
        self.game_prefix = "/api/v1/game" if self.via_gateway else ""
        self.auth_prefix = "/api/v1/auth_service" if self.via_gateway else ""
        self.match_prefix = "/api/v1/match_service" if self.via_gateway else ""
        self.username = f"locust_{uuid.uuid4().hex[:8]}"
        self.player_id = None

        with self.client.post(
            f"{self.auth_prefix}/api/register",
            json={"username": self.username, "password": "Password123!"},
            name="/api/register",
            catch_response=True,
        ) as res:
            if res.status_code in (200, 201):
                data = res.json()
                self.player_id = data.get("idUser") or data.get("userId")
                res.success()
            elif res.status_code == 404 and not self.via_gateway:
                res.success()

    @task(3)
    def get_initial_board(self):
        self.client.get(f"{self.game_prefix}/api/board/initial", name="/api/board/initial")

    @task(2)
    def get_famous_games(self):
        self.client.get(f"{self.game_prefix}/api/games/famous", name="/api/games/famous")

    @task(2)
    def create_and_play_game(self):
        created = self.client.post(f"{self.game_prefix}/api/games", name="/api/games [create]")
        if created.status_code in (200, 201):
            game_id = created.json().get("idGame")
            if game_id:
                self.client.put(
                    f"{self.game_prefix}/api/games?id={game_id}&move=e2e4",
                    name="/api/games [move]",
                )
                self.client.get(f"{self.game_prefix}/api/games?id={game_id}", name="/api/games [get]")

    @task(1)
    def create_match_room(self):
        if not self.player_id:
            return
        res = self.client.post(
            f"{self.match_prefix}/api/matches",
            json={"whitePlayerId": self.player_id, "timeControl": "FIVE_MINUTES", "hostColor": "WHITE"},
            name="/api/matches [create]",
        )
        if res.status_code in (200, 201):
            code = res.json().get("code")
            if code:
                self.client.get(f"{self.match_prefix}/api/matches/{code}", name="/api/matches/{code}")
