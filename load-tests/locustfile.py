import uuid
from locust import HttpUser, task, between


class ChessUser(HttpUser):
    wait_time = between(0.5, 2.0)

    def on_start(self):
        self.username = f"locust_{uuid.uuid4().hex[:8]}"
        self.player_id = None
        with self.client.post(
            "/api/register",
            json={"username": self.username, "password": "Password123!"},
            name="/api/register",
            catch_response=True,
        ) as res:
            if res.status_code in (200, 201):
                data = res.json()
                self.player_id = data.get("idUser") or data.get("userId")
                res.success()
            elif res.status_code == 404:
                res.success()

    @task(3)
    def get_initial_board(self):
        self.client.get("/api/board/initial", name="/api/board/initial")

    @task(2)
    def get_famous_games(self):
        self.client.get("/api/games/famous", name="/api/games/famous")

    @task(2)
    def create_and_play_game(self):
        created = self.client.post("/api/games", name="/api/games [create]")
        if created.status_code in (200, 201):
            game_id = created.json().get("idGame")
            if game_id:
                self.client.put(
                    f"/api/games?id={game_id}&move=e2e4",
                    name="/api/games [move]",
                )
                self.client.get(f"/api/games?id={game_id}", name="/api/games [get]")

    @task(1)
    def create_match_room(self):
        if not self.player_id:
            return
        res = self.client.post(
            "/api/matches",
            json={
                "playerId": self.player_id,
                "playerName": self.username,
                "color": "WHITE",
                "initialSeconds": 300,
                "incrementSeconds": 0,
            },
            name="/api/matches [create]",
        )
        if res.status_code in (200, 201):
            code = res.json().get("code")
            if code:
                self.client.get(f"/api/matches/{code}", name="/api/matches/{code}")
