from fastapi import FastAPI

app = FastAPI()

user_money = 1000

class Card:
    def __init__(self, value, suit, strength):
        self.value = value
        self.suit = suit
        self.strength = strength

    def formatt(self) -> None:
        if self.value > 10:
            self.strength = 10
        else:
            self.strength = self.value

    def is_ace(self) -> bool:
        return self.value == 1

class Deck:
    def __init__(self):
        self._cards = []

    def create_cards(self):
        for n in range(1, 14):
            for s in ["clubs", "spades", "diamonds", "hearts"]:
                pass