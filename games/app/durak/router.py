from fastapi import Depends

from app.auth import get_user_id
from app.router import game_router

from .schemas import Card, GameState
from .service import sessions

router = game_router(sessions, GameState)


@router.post("/games/{game_id}/attack", response_model=GameState)
def attack(game_id: str, card: Card, user: str = Depends(get_user_id)):
    return sessions.act(user, game_id, lambda g: g.attack((card.rank, card.suit)))


@router.post("/games/{game_id}/defend", response_model=GameState)
def defend(game_id: str, card: Card, user: str = Depends(get_user_id)):
    return sessions.act(user, game_id, lambda g: g.defend((card.rank, card.suit)))


@router.post("/games/{game_id}/take", response_model=GameState)
def take(game_id: str, user: str = Depends(get_user_id)):
    return sessions.act(user, game_id, lambda g: g.take())


@router.post("/games/{game_id}/done", response_model=GameState)
def done(game_id: str, user: str = Depends(get_user_id)):
    return sessions.act(user, game_id, lambda g: g.done())
