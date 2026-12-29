from app.sessions import GameSessions

from .logic import Game
from .schemas import Card, GameState, Pair


def _card(card) -> Card | None:
    return Card(rank=card[0], suit=card[1]) if card else None


def to_state(game_id: str, session_id: str | None, game: Game) -> GameState:
    return GameState(
        id=game_id,
        session_id=session_id,
        hand=[_card(c) for c in game.hands["player"]],
        bot_cards=len(game.hands["bot"]),
        table=[Pair(attack=_card(a), defence=_card(d)) for a, d in game.table],
        trump_card=_card(game.deck[0]) if game.deck else None,
        trump=game.trump,
        deck_left=len(game.deck),
        attacker=game.attacker,
        result=game.result,
    )


sessions = GameSessions("durak", Game, to_state)
