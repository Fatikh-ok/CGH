from fastapi import APIRouter, Depends

from app.auth import get_user_id

from . import service
from .schemas import GameState

router = APIRouter(prefix="/api/blackjack/games", tags=["blackjack"])


@router.post("", response_model=GameState)
def start(user: str = Depends(get_user_id)):
    return service.start(user)


@router.get("/current", response_model=GameState)
def current(user: str = Depends(get_user_id)):
    return service.current(user)


@router.post("/{game_id}/hit", response_model=GameState)
def hit(game_id: str, user: str = Depends(get_user_id)):
    return service.act(user, game_id, "hit")


@router.post("/{game_id}/stand", response_model=GameState)
def stand(game_id: str, user: str = Depends(get_user_id)):
    return service.act(user, game_id, "stand")
