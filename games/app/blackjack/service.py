# тут храним партии в течении одного процесса (пропадают при перезапуске)

from threading import Lock
from uuid import uuid4

from fastapi import HTTPException

from .logic import Game, hand_value
from .schemas import Card, GameState


games: dict[str, tuple[str, Game]] = {}  # user_id -> (game_id, game)
lock = Lock()


def _state(game_id: str, game: Game) -> GameState:
    dealer = game.dealer if game.result else game.dealer[:1]  # прячем вторую карту
    return GameState(
        id=game_id,
        player=[Card(rank=r, suit=s) for r, s in game.player],
        dealer=[Card(rank=r, suit=s) for r, s in dealer],
        player_score=hand_value(game.player),
        dealer_score=hand_value(dealer),
        result=game.result,
    )


def start(user_id: str) -> GameState:
    with lock:
        current = games.get(user_id)
        if current and not current[1].result:  # нельзя сбросить плохую раздачу
            return _state(*current)
        games[user_id] = (str(uuid4()), Game())
        return _state(*games[user_id])


def current(user_id: str) -> GameState:
    with lock:
        if user_id not in games:
            raise HTTPException(404, "Партии нет")
        return _state(*games[user_id])


def act(user_id: str, game_id: str, action: str) -> GameState:
    with lock:
        entry = games.get(user_id)
        if not entry or entry[0] != game_id:
            raise HTTPException(404, "Партия не найдена")
        game = entry[1]
        try:
            game.hit() if action == "hit" else game.stand()
        except ValueError as e:
            raise HTTPException(409, str(e))
        return _state(game_id, game)
