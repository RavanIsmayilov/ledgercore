#!/usr/bin/env python3
import json
import sys
import urllib.request
import uuid
from datetime import datetime, timedelta, timezone
from pathlib import Path

BASE_URL = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
SAMPLE = Path(__file__).parent.parent / "frontend/src/demo/caspian-coffee.json"


class Ledger:
    def __init__(self, base_url):
        self.root = f"{base_url}/api/v1"
        self.token = None

    def call(self, method, path, body=None):
        headers = {"Content-Type": "application/json", "Idempotency-Key": str(uuid.uuid4())}
        if self.token:
            headers["Authorization"] = f"Bearer {self.token}"
        data = json.dumps(body).encode() if body is not None else None
        request = urllib.request.Request(self.root + path, data=data, headers=headers, method=method)
        with urllib.request.urlopen(request) as response:
            return json.loads(response.read() or "null")

    def post(self, path, body):
        return self.call("POST", path, body)


def sign_up(ledger):
    login = {"email": f"demo-{uuid.uuid4().hex[:8]}@example.com", "password": uuid.uuid4().hex}
    ledger.post("/auth/register", {**login, "fullName": "Demo Owner"})
    ledger.token = ledger.post("/auth/login", login)["accessToken"]
    return login


def open_books(ledger, sample):
    slug = f"caspian-{uuid.uuid4().hex[:8]}"
    tenant = f"/tenants/{ledger.post('/tenants', {**sample['company'], 'slug': slug})['id']}"
    currency = sample["company"]["baseCurrency"]
    accounts = {
        account["name"]: ledger.post(f"{tenant}/accounts", {**account, "currency": currency})["id"]
        for account in sample["accounts"]
    }
    return tenant, currency, accounts


def post_transactions(ledger, sample, tenant, currency, accounts):
    now = datetime.now(timezone.utc)
    for transaction in sample["transactions"]:
        effective_at = now - timedelta(minutes=transaction["minutesAgo"])
        posted = ledger.post(f"{tenant}/transactions", {
            "description": transaction["description"],
            "effectiveAt": effective_at.isoformat(),
            "entries": [
                {"accountId": accounts[entry["account"]], "direction": entry["side"],
                 "amount": entry["amount"], "currency": currency}
                for entry in transaction["entries"]
            ],
        })
        if reason := transaction.get("reversedBecause"):
            ledger.post(f"{tenant}/transactions/{posted['id']}/reversals", {"reason": reason})


def main():
    sample = json.loads(SAMPLE.read_text(encoding="utf-8"))
    ledger = Ledger(BASE_URL)
    login = sign_up(ledger)
    tenant, currency, accounts = open_books(ledger, sample)
    post_transactions(ledger, sample, tenant, currency, accounts)
    today = datetime.now(timezone.utc).date().isoformat()
    ledger.post(f"{tenant}/reconciliation-runs", {"periodStart": today, "periodEnd": today})
    print(f"Open {BASE_URL} and sign in")
    print(f"Email:    {login['email']}")
    print(f"Password: {login['password']}")


if __name__ == "__main__":
    main()
