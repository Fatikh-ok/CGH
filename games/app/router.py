from fastapi import APIRouter, Depends

from app.auth import get_user_id
from app.sessions import GameSessions


def game_router(sessions: GameSessions, state_model) -> APIRouter:
    """Общие адреса всех игр. Ходы каждая игра добавляет сама."""
    router = APIRouter(prefix=f"/api/{sessions.code}", tags=[sessions.code])

    @router.post("/games", response_model=state_model)
    def start(user: str = Depends(get_user_id)):
        return sessions.start(user)

    @router.get("/games/current", response_model=state_model)
    def current(user: str = Depends(get_user_id)):
        return sessions.current(user)

    @router.post("/session/end")
    def end_session(user: str = Depends(get_user_id)):
        return sessions.end(user)

    @router.post("/session/leave")
    def leave_session(user: str = Depends(get_user_id)):
        return sessions.leave(user)

    return router
