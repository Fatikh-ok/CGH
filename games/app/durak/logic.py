"""
Подкидной дурак 1 на 1 против бота
36 карт
без переводов.
"""
import random

RANKS = ["6", "7", "8", "9", "10", "J", "Q", "K", "A"]
SUITS = ["♠", "♥", "♦", "♣"]


def new_deck() -> list[tuple[str, str]]:
    deck = [(r, s) for r in RANKS for s in SUITS]
    random.SystemRandom().shuffle(deck)
    return deck


def beats(defence, attack, trump: str) -> bool:
    if defence[1] == attack[1]:
        return RANKS.index(defence[0]) > RANKS.index(attack[0])
    return defence[1] == trump


class Game:
    def __init__(self, deck=None):
        self.deck = new_deck() if deck is None else deck
        self.trump = self.deck[0][1]  # нижняя карта колоды, её берут последней
        self.hands = {"player": [], "bot": []}
        self.table = []  # пары [атака, защита или None]
        self.result = None  # None, пока партия идёт; затем win / lose / push
        self._refill("player")
        self.attacker = self._first_attacker()
        self._bot_turn()

    # --- ходы игрока ---

    def attack(self, card):
        self._check_turn("player")
        self._check_card(card)
        if self.table and card[0] not in self._table_ranks():
            raise ValueError("Подкинуть можно только достоинство которое уже на столе")
        self._put_attack("player", card)
        answers = [c for c in self.hands["bot"] if beats(c, card, self.trump)]
        if not answers:
            self._end_round(taken_by="bot")
            return
        self._put_defence("bot", min(answers, key=self._value))
        if not self.hands["player"] or not self.hands["bot"]:
            self._end_round()

    def done(self):
        """Бито"""
        self._check_turn("player")
        if not self.table:
            raise ValueError("Сначала походите")
        self._end_round()

    def defend(self, card):
        self._check_turn("bot")
        self._check_card(card)
        if not beats(card, self.table[-1][0], self.trump):
            raise ValueError("Этой картой нельзя отбиться")
        self._put_defence("player", card)
        extra = [c for c in self.hands["bot"]
                 if c[0] in self._table_ranks() and c[1] != self.trump]
        if extra and self.hands["player"]:
            self._put_attack("bot", min(extra, key=self._value))
        else:
            self._end_round()

    def take(self):
        self._check_turn("bot")
        self._end_round(taken_by="player")

    # --- внутреннее ---

    def _value(self, card) -> int:
        """Чем меньше число, тем охотнее бот расстаётся с картой."""
        return RANKS.index(card[0]) + (len(RANKS) if card[1] == self.trump else 0)

    def _table_ranks(self) -> set:
        return {card[0] for pair in self.table for card in pair if card}

    def _check_turn(self, attacker: str):
        if self.result:
            raise ValueError("Партия уже закончена")
        if self.attacker != attacker:
            raise ValueError("Сейчас другой ход")

    def _check_card(self, card):
        if card not in self.hands["player"]:
            raise ValueError("Такой карты у вас нет")

    def _put_attack(self, who: str, card):
        # Лимит атак по картам защитника соблюдается сам: на каждую атаку
        # отвечают сразу, а с пустой рукой раунд заканчивается.
        self.hands[who].remove(card)
        self.table.append([card, None])

    def _put_defence(self, who: str, card):
        self.hands[who].remove(card)
        self.table[-1][1] = card

    def _end_round(self, taken_by: str | None = None):
        attacker = self.attacker
        defender = "bot" if attacker == "player" else "player"
        if taken_by:
            self.hands[taken_by] += [c for pair in self.table for c in pair if c]
        else:
            self.attacker = defender  # отбился, теперь атакует
        self.table = []
        self._refill(attacker)  # первым добирает атаковавший
        player, bot = self.hands["player"], self.hands["bot"]
        if not player or not bot:  # возможно только при пустой колоде
            self.result = "push" if not player and not bot else "win" if not player else "lose"
            return
        self._bot_turn()

    def _refill(self, first: str):
        second = "bot" if first == "player" else "player"
        for who in (first, second):
            while self.deck and len(self.hands[who]) < 6:
                self.hands[who].append(self.deck.pop())

    def _first_attacker(self) -> str:
        """Первым ходит владелец младшего козыря, без козырей — игрок."""
        trumps = [(RANKS.index(r), who) for who, hand in self.hands.items()
                  for r, s in hand if s == self.trump]
        return min(trumps)[1] if trumps else "player"

    def _bot_turn(self):
        if self.attacker == "bot" and not self.table:
            self._put_attack("bot", min(self.hands["bot"], key=self._value))