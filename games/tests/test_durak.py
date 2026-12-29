import random

from app.durak.logic import RANKS, SUITS, Game, beats


def test_beats():
    assert beats(("7", "♠"), ("6", "♠"), "♥")
    assert beats(("6", "♥"), ("A", "♠"), "♥")
    assert not beats(("A", "♦"), ("6", "♠"), "♥")


def play_random(game):
    """Случайные допустимые ходы до конца партии"""
    for _ in range(2000):
        if game.result:
            return
        cards = list(game.hands["player"])
        random.shuffle(cards)
        if game.attacker == "player":
            for card in cards:
                if not game.table or card[0] in game._table_ranks():
                    game.attack(card)
                    break
            else:
                game.done()
        else:
            for card in cards:
                if beats(card, game.table[-1][0], game.trump):
                    game.defend(card)
                    break
            else:
                game.take()
        total = len(game.deck) + sum(map(len, game.hands.values()))
        total += sum(1 for pair in game.table for c in pair if c)
        assert total <= len(RANKS) * len(SUITS)
    raise AssertionError("партия не закончилась")


def test_random_games_finish():
    random.seed(1)
    for _ in range(500):
        play_random(Game())
