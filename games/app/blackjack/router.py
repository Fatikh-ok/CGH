from fastapi import Depends

from app.auth import get_user_id
from app.router import game_router

from .logic import Game
from .schemas import GameState
from .service import sessions

router = game_router(sessions, GameState)


@router.post("/games/{game_id}/hit", response_model=GameState)
def hit(game_id: str, user: str = Depends(get_user_id)):
    return sessions.act(user, game_id, Game.hit)


@router.post("/games/{game_id}/stand", response_model=GameState)
def stand(game_id: str, user: str = Depends(get_user_id)):
    return sessions.act(user, game_id, Game.stand)
