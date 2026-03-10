import uuid
from datetime import datetime
from sqlalchemy import Column, Integer, String, DateTime
from sqlalchemy.dialects.postgresql import UUID
from app.database import Base


class NumeroEstratto(Base):
    __tablename__ = "numeri_estratti"
    __table_args__ = {"schema": "service_b"}

    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    numero_vincente = Column(Integer, nullable=False)
    username = Column(String(100), nullable=False)
    created_at = Column(DateTime, nullable=False, default=datetime.utcnow)
