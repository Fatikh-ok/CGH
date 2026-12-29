from pydantic import BaseModel


class Card(BaseModel):
    rank: str
    suit: str


class Pair(BaseModel):
    attack: Card
    defence: Card | None


class GameState(BaseModel):
    id: str
    session_id: str | None
    hand: list[Card]
    bot_cards: int  # карты бота не показываем
    table: list[Pair]
    trump_card: Card | None  # None, когда колода кончилась
    trump: str
    deck_left: int
    attacker: str  # player / bot
    result: str | None
