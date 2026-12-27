from fastapi import APIRouter, Depends

from app.auth import get_user_id

from . import service
from .schemas import GameState

router = APIRouter(prefix="/api/blackjack", tags=["blackjack"])


@router.post("/games", response_model=GameState)
def start(user: str = Depends(get_user_id)):
    return service.start(user)


@router.get("/games/current", response_model=GameState)
def current(user: str = Depends(get_user_id)):
    return service.current(user)


@router.post("/games/{game_id}/hit", response_model=GameState)
def hit(game_id: str, user: str = Depends(get_user_id)):
    return service.act(user, game_id, "hit")


@router.post("/games/{game_id}/stand", response_model=GameState)
def stand(game_id: str, user: str = Depends(get_user_id)):
    return service.act(user, game_id, "stand")


@router.post("/session/end")
def end_session(user: str = Depends(get_user_id)):
    return service.end_session(user)
