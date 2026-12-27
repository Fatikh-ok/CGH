from app.blackjack import service
from app.blackjack.logic import Game, hand_value


def cards(*ranks):
    return [(r, "♠") for r in ranks]


def deck(*ranks):
    """Ранги в порядке выдачи: 2 игроку, 2 дилеру, дальше добор."""
    return cards(*reversed(ranks))


def test_aces():
    assert hand_value(cards("A", "K")) == 21
    assert hand_value(cards("A", "A", "9")) == 21
    assert hand_value(cards("A", "9", "5")) == 15


def test_bust():
    game = Game(deck("10", "6", "10", "7", "K"))
    game.hit()
    assert game.result == "lose"


def test_dealer_draws_to_17():
    game = Game(deck("10", "9", "10", "6", "10"))
    game.stand()
    assert game.result == "win"


def test_blackjack():
    assert Game(deck("A", "K", "10", "9")).result == "win"


def test_session_counts_wins(monkeypatch):
    monkeypatch.setattr(service, "JAVA_URL", "")
    monkeypatch.setattr(service, "Game", lambda: Game(deck("A", "K", "10", "9")))
    service.start("u1")
    service.start("u1")
    assert service.end_session("u1") == {"wins": 2}
    assert service.end_session("u1") == {"wins": 0}
