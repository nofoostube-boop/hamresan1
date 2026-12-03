from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from typing import Literal

app = FastAPI(title="HamResan API", version="0.1.0")

Platform = Literal["eitaa", "soroush", "rubika", "bale"]

class Destination(BaseModel):
    platform: Platform
    channel_id: str

class PublishRequest(BaseModel):
    text: str = ""
    media_url: str | None = None
    destinations: list[Destination] = Field(min_length=1)

class DestinationResult(BaseModel):
    platform: Platform
    channel_id: str
    status: Literal["queued", "sent", "failed", "not_configured"]
    detail: str

class PublishResponse(BaseModel):
    post_id: str
    results: list[DestinationResult]

@app.get("/health")
def health():
    return {"ok": True, "service": "hamresan-api"}

@app.post("/v1/publish", response_model=PublishResponse)
async def publish(req: PublishRequest):
    if not req.text.strip() and not req.media_url:
        raise HTTPException(422, "text or media_url is required")
    # Safe starter behavior: no fake delivery. Real provider adapters and auth
    # must be configured before this endpoint can queue external messages.
    results = [
        DestinationResult(
            platform=d.platform,
            channel_id=d.channel_id,
            status="not_configured",
            detail="Provider adapter/API credentials are not configured; no message was sent."
        ) for d in req.destinations
    ]
    return PublishResponse(post_id="draft-preview", results=results)
