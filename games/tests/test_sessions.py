"""Сессии и отправка в хаб: одинаково для всех игр."""
import json
from contextlib import nullcontext
from types import SimpleNamespace

import pytest

from app import sessions as core
from app.main import GAMES


def make(code="blackjack"):
    """Любая партия выигрывается сразу."""
    return core.GameSessions(code, lambda: SimpleNamespace(result="win"),
                             lambda game_id, session_id, game: session_id)


@pytest.fixture
def java(monkeypatch):
    fake = SimpleNamespace(sent=[], down=False)

    def urlopen(request, timeout):
        fake.sent.append(json.loads(request.data))
        if fake.down:
            raise OSError("нет связи")
        return nullcontext()

    monkeypatch.setattr(core, "JAVA_URL", "http://java/api/game-results")
    monkeypatch.setattr(core, "urlopen", urlopen)
    return fake


@pytest.mark.parametrize("code", [s.code for s, _ in GAMES])
def test_end_sends_what_java_expects(java, code):
    game = make(code)
    session_id = game.start("7")
    game.start("7")
    assert game.end("7") == {"session_id": session_id, "wins": 2, "sent": True}
    assert java.sent == [{"userId": 7, "game": code, "sessionId": session_id, "wins": 2}]


def test_leave_sends_once(java):
    game = make()
    game.start("7")
    game.leave("7")
    game.leave("7")
    assert len(java.sent) == 1


def test_java_down_then_retry_with_same_id(java):
    game = make()
    java.down = True
    session_id = game.start("7")
    assert game.end("7")["sent"] is False
    java.down = False
    game.flush()
    game.flush()
    assert [r["sessionId"] for r in java.sent] == [session_id] * 2
    assert not game.pending


def test_idle_session_is_closed(java, monkeypatch):
    game = make()
    game.start("7")
    game.flush()
    assert not java.sent
    monkeypatch.setattr(core, "IDLE_TIMEOUT", 0)
    game.flush()
    assert len(java.sent) == 1
