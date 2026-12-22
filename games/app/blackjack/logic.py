# вся логика игры хранится тут (без веба)

import random

RANKS = ["A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"]
SUITS = ["♠", "♥", "♦", "♣"]


def new_deck() -> list[tuple[str, str]]:
    deck = [(r, s) for r in RANKS for s in SUITS]
    random.SystemRandom().shuffle(deck)
    return deck


def hand_value(cards) -> int:
    total, aces = 0, 0
    for rank, _ in cards:
        if rank == "A":
            total, aces = total + 11, aces + 1
        elif rank in ("J", "Q", "K"):
            total += 10
        else:
            total += int(rank)
    while total > 21 and aces:
        total, aces = total - 10, aces - 1
    return total


def is_blackjack(cards) -> bool:
    return len(cards) == 2 and hand_value(cards) == 21


class Game:
    def __init__(self, deck=None):
        self.deck = new_deck() if deck is None else deck
        self.player = [self.deck.pop(), self.deck.pop()]
        self.dealer = [self.deck.pop(), self.deck.pop()]
        self.result = None  # None, пока партия идёт; затем win / lose / push
        if is_blackjack(self.player) or is_blackjack(self.dealer):
            self._finish()

    def hit(self):
        self._check_active()
        self.player.append(self.deck.pop())
        if hand_value(self.player) > 21:
            self.result = "lose"
        elif hand_value(self.player) == 21:
            self.stand()

    def stand(self):
        self._check_active()
        while hand_value(self.dealer) < 17:  # дилер стоит на любых 17
            self.dealer.append(self.deck.pop())
        self._finish()

    def _check_active(self):
        if self.result:
            raise ValueError("Партия уже закончена")

    def _finish(self):
        p, d = hand_value(self.player), hand_value(self.dealer)
        pb, db = is_blackjack(self.player), is_blackjack(self.dealer)
        if pb or db:
            self.result = "push" if pb and db else "win" if pb else "lose"
        elif d > 21 or p > d:
            self.result = "win"
        else:
            self.result = "push" if p == d else "lose"
