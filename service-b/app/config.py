import os

_db_url = os.environ["DB_URL"]
_db_user = os.environ["DB_USERNAME"]
_db_pass = os.environ["DB_PASSWORD"]
DATABASE_URL = _db_url.replace("://", f"://{_db_user}:{_db_pass}@", 1)
SQS_ALFA_URL = os.environ["SQS_ALFA_URL"]
