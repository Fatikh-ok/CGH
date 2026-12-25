'''
36 карт
без подкидываний (2 игрока) и переводов
лимит карт на стол по количеству карт у защиты
'''

import random

RANKS = ["6", "7", "8", "9", "10", "J", "Q", "K", "A"]
SUITS = ["♠", "♥", "♦", "♣"]

# Формат карты (номенал, масть)
def new_deck() -> list[tuple[str, str]]:
    deck = [(r, s) for r in RANKS for s in SUITS]
    random.SystemRandom().shuffle(deck)
    return deck

def new_trump() -> str:
    return random.choice(SUITS)

class Player:
    def __init__(self):
        self._hand = []
    
    def is_empty_handed(self) -> bool:
        return not self._hand

class Slot:
    def __init__(self):
        self._cards = []
    
    def get_ranks(self) -> list:
        has = []
        for c in self._cards:
            has.append(c[0])
        return has
    
    def add_attack(self, card: tuple):
        self._cards.append(card)
    
    def add_defend(self, card: tuple): 
        pass

class Table:
    def __init__(self):
        self.slots = []
    
    def add_slot(self, defending: Player, card: tuple):
        if defending.is_empty_handed(): return False
        pos = []
        for s in self.slots:
            pos.extend(s.get_ranks())
        if card[0] in pos: 
            self.slots.append(Slot())

    def _has_cards(self):
        pass

    def check(self):
        if slots:
            for i in slots:
                if len(i) != 2: return False
        return True


class Game:
    def __init__(self):
        self._trump = new_trump()
        self._deck = new_deck()
    
    def get_card(self) -> tuple[str, str]:
        return self._deck.pop()