from app.sessions import GameSessions

from .logic import Game, hand_value
from .schemas import Card, GameState


def to_state(game_id: str, session_id: str | None, game: Game) -> GameState:
    dealer = game.dealer if game.result else game.dealer[:1]  # прячем вторую карту
    return GameState(
        id=game_id,
        session_id=session_id,
        player=[Card(rank=r, suit=s) for r, s in game.player],
        dealer=[Card(rank=r, suit=s) for r, s in dealer],
        player_score=hand_value(game.player),
        dealer_score=hand_value(dealer),
        result=game.result,
    )


sessions = GameSessions("blackjack", Game, to_state)
