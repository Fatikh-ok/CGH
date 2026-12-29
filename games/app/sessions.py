"""Общее для всех игр: партии, сессии и отправка побед в хаб (Java)."""
import json
import os
from threading import Lock
from time import monotonic
from urllib.request import Request, urlopen
from uuid import uuid4

from fastapi import HTTPException

JAVA_URL = os.getenv("JAVA_URL", "")        # полный адрес эндпоинта Java
SERVICE_KEY = os.getenv("SERVICE_KEY", "")  # общий ключ Python и Java
IDLE_TIMEOUT = 5 * 60  # секунд без ходов, после которых сессия закрывается сама


class GameSessions:
    """Один экземпляр на игру. Всё в памяти, работает только с одним процессом.

    new_game() создаёт партию; у неё должно быть поле result (None / win / ...).
    to_state(game_id, session_id, game) превращает партию в ответ для страницы.
    """

    def __init__(self, code: str, new_game, to_state):
        self.code = code  # такой же code, как у игры в базе Java
        self.new_game = new_game
        self.to_state = to_state
        self.games = {}     # user_id -> (game_id, game)
        self.sessions = {}  # user_id -> {"id", "wins", "seen"}
        self.pending = {}   # session_id -> (user_id, wins), ещё не в Java
        self.sending = set()
        self.lock = Lock()

    # --- партии ---

    def start(self, user_id: str):
        with self.lock:
            entry = self.games.get(user_id)
            if not entry or entry[1].result:  # незаконченную партию сбросить нельзя
                entry = self.games[user_id] = (str(uuid4()), self.new_game())
            self._touch(user_id, entry[1])
            return self._state(user_id, entry)

    def current(self, user_id: str):
        with self.lock:
            if user_id not in self.games:
                raise HTTPException(404, "Партии нет")
            return self._state(user_id, self.games[user_id])

    def act(self, user_id: str, game_id: str, move):
        with self.lock:
            entry = self.games.get(user_id)
            if not entry or entry[0] != game_id:
                raise HTTPException(404, "Партия не найдена")
            game = entry[1]
            if game.result:  # иначе победа могла бы посчитаться дважды
                raise HTTPException(409, "Партия уже закончена")
            try:
                move(game)
            except ValueError as e:
                raise HTTPException(409, str(e))
            self._touch(user_id, game)
            return self._state(user_id, entry)

    # --- сессии ---

    def end(self, user_id: str) -> dict:
        """Кнопка «Выйти из игры»."""
        with self.lock:
            entry = self.games.get(user_id)
            if entry and not entry[1].result:
                raise HTTPException(409, "Сначала доиграйте партию")
            session_id, wins = self._close(user_id)
            self.games.pop(user_id, None)
            queued = [sid for sid, (uid, _) in self.pending.items() if uid == user_id]
        # Если Java недоступна, игрока не держим: победы в очереди, flush() повторит
        sent = all([self._send(sid) for sid in queued])
        return {"session_id": session_id, "wins": wins, "sent": sent}

    def leave(self, user_id: str) -> dict:
        """Вкладку закрыли или обновили: отправляем победы, партию не трогаем."""
        with self.lock:
            session_id, wins = self._close(user_id)
        sent = self._send(session_id) if session_id else True
        return {"session_id": session_id, "wins": wins, "sent": sent}

    def flush(self, everyone: bool = False):
        """Закрывает брошенные сессии и повторяет неудачные отправки."""
        with self.lock:
            for user_id, session in list(self.sessions.items()):
                if everyone or monotonic() - session["seen"] >= IDLE_TIMEOUT:
                    self._close(user_id)
            queued = list(self.pending)
        for session_id in queued:
            self._send(session_id)

    # --- внутреннее ---

    def _state(self, user_id, entry):
        game_id, game = entry
        return self.to_state(game_id, self.sessions.get(user_id, {}).get("id"), game)

    def _touch(self, user_id, game):
        session = self.sessions.setdefault(user_id, {"id": str(uuid4()), "wins": 0})
        session["seen"] = monotonic()
        if game.result == "win":
            session["wins"] += 1

    def _close(self, user_id):
        """Вызывать под lock. Закрытая сессия не меняется: Java учитывает
        каждый sessionId один раз, поэтому повторная отправка безопасна."""
        session = self.sessions.pop(user_id, None)
        if not session:
            return None, 0
        if session["wins"]:
            self.pending[session["id"]] = (user_id, session["wins"])
        return session["id"], session["wins"]

    def _send(self, session_id: str) -> bool:
        with self.lock:
            if session_id not in self.pending:
                return True
            if session_id in self.sending:
                return False
            self.sending.add(session_id)
            user_id, wins = self.pending[session_id]
        sent = False
        try:
            if JAVA_URL:
                body = json.dumps({"userId": int(user_id), "game": self.code,
                                   "sessionId": session_id, "wins": wins}).encode()
                headers = {"Content-Type": "application/json", "X-Service-Key": SERVICE_KEY}
                with urlopen(Request(JAVA_URL, data=body, headers=headers), timeout=5):
                    pass
            else:
                print(f"[{self.code}] побед у {user_id}: {wins} (сессия {session_id})")
            sent = True
        except OSError as e:  # HTTPError тоже сюда: код ответа будет в тексте
            print(f"[{self.code}] не удалось отправить сессию {session_id}: {e}")
        finally:
            with self.lock:
                self.sending.discard(session_id)
                if sent:
                    self.pending.pop(session_id, None)
        return sent
