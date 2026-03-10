import json
import logging
import threading
import boto3
from app.config import SQS_ALFA_URL
from app.database import SessionLocal
from app.models import NumeroEstratto

logger = logging.getLogger(__name__)
sqs = boto3.client("sqs")


def poll_sqs():
    logger.info("SQS consumer started, polling %s", SQS_ALFA_URL)
    while True:
        try:
            response = sqs.receive_message(
                QueueUrl=SQS_ALFA_URL,
                MaxNumberOfMessages=10,
                WaitTimeSeconds=20,
            )
            messages = response.get("Messages", [])
            for msg in messages:
                process_message(msg)
                sqs.delete_message(
                    QueueUrl=SQS_ALFA_URL,
                    ReceiptHandle=msg["ReceiptHandle"],
                )
        except Exception:
            logger.exception("Error polling SQS")


def process_message(msg):
    body = json.loads(msg["Body"])
    # SNS wraps the message in a "Message" field
    if "Message" in body:
        payload = json.loads(body["Message"])
    else:
        payload = body

    db = SessionLocal()
    try:
        record = NumeroEstratto(
            numero_vincente=payload["numeroVincente"],
            username=payload["username"],
        )
        db.add(record)
        db.commit()
        logger.info("Saved numero_vincente=%d for user=%s", payload["numeroVincente"], payload["username"])
    except Exception:
        db.rollback()
        logger.exception("Error processing message")
    finally:
        db.close()


def start_consumer():
    thread = threading.Thread(target=poll_sqs, daemon=True)
    thread.start()
