import json
import os
from threading import Lock
from urllib.request import Request, urlopen
from uuid import uuid4

from fastapi import HTTPException

from .logic import Game, hand_value
from .schemas import Card, GameState

# Всё в памяти: пропадает при перезапуске, работает только с одним процессом
games: dict[str, tuple[str, Game]] = {}  # user_id -> (game_id, game)
wins: dict[str, int] = {}                # победы за текущую сессию
lock = Lock()

JAVA_URL = os.getenv("JAVA_URL", "")        # полный адрес эндпоинта Java
SERVICE_KEY = os.getenv("SERVICE_KEY", "")  # общий ключ Python и Java


def _count(user_id: str, game: Game):
    if game.result == "win":
        wins[user_id] = wins.get(user_id, 0) + 1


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
        _count(user_id, games[user_id][1])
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
        _count(user_id, game)
        return _state(game_id, game)


def end_session(user_id: str) -> dict:
    with lock:
        entry = games.get(user_id)
        if entry and not entry[1].result:
            raise HTTPException(409, "Сначала доиграйте партию")
        count = wins.pop(user_id, 0)
    if JAVA_URL:
        body = json.dumps({"userId": user_id, "game": "blackjack", "wins": count}).encode()
        headers = {"Content-Type": "application/json", "X-Service-Key": SERVICE_KEY}
        try:
            with urlopen(Request(JAVA_URL, data=body, headers=headers), timeout=5):
                pass
        except OSError:
            with lock:  # не получилось: возвращаем победы, можно повторить
                wins[user_id] = wins.get(user_id, 0) + count
            raise HTTPException(502, "Java не отвечает, попробуйте ещё раз")
    else:
        print(f"Побед у {user_id}: {count}")
    with lock:
        if user_id in games and games[user_id][1].result:
            del games[user_id]
    return {"wins": count}
