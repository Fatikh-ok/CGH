from pydantic import BaseModel


class Card(BaseModel):
    rank: str
    suit: str


class GameState(BaseModel):
    id: str
    player: list[Card]
    dealer: list[Card]
    player_score: int
    dealer_score: int
    result: str | None
