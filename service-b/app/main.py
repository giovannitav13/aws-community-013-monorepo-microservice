import logging
from contextlib import asynccontextmanager
from fastapi import FastAPI, Depends
from sqlalchemy.orm import Session
from app.database import get_db, init_schema, engine, Base
from app.models import NumeroEstratto
from app.sqs_consumer import start_consumer

logging.basicConfig(level=logging.INFO)


@asynccontextmanager
async def lifespan(app: FastAPI):
    init_schema()
    Base.metadata.create_all(bind=engine)
    start_consumer()
    yield


app = FastAPI(title="Service B - History Service", lifespan=lifespan)


@app.get("/numeri-estratti")
def get_numeri_estratti(db: Session = Depends(get_db)):
    results = (
        db.query(NumeroEstratto)
        .order_by(NumeroEstratto.created_at.desc())
        .limit(20)
        .all()
    )
    numeri = [r.numero_vincente for r in results]
    return {"numeri": numeri}


@app.get("/health")
def health():
    return {"status": "ok"}
