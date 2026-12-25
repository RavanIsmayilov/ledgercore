#!/usr/bin/env bash
# Manual smoke test for LedgerCore. Requires: app running on :8080, curl, python3.
set -e
BASE=http://localhost:8080/api/v1
EMAIL="user_$(date +%s)@test.com"

echo "== register =="
curl -s -X POST $BASE/auth/register -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL\",\"password\":\"password123\",\"fullName\":\"Test User\"}"
echo

echo "== login =="
LOGIN=$(curl -s -X POST $BASE/auth/login -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL\",\"password\":\"password123\"}")
ACCESS=$(echo "$LOGIN" | python3 -c "import sys,json; print(json.load(sys.stdin)['accessToken'])")
echo "accessToken acquired"

echo "== create tenant =="
SLUG="acme-$(date +%s)"
TENANT=$(curl -s -X POST $BASE/tenants -H "Authorization: Bearer $ACCESS" -H "Content-Type: application/json" \
  -d "{\"name\":\"Acme\",\"slug\":\"$SLUG\",\"baseCurrency\":\"USD\"}")
echo "$TENANT"
TENANT_ID=$(echo "$TENANT" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

echo "== create accounts =="
ACC1=$(curl -s -X POST "$BASE/tenants/$TENANT_ID/accounts" -H "Authorization: Bearer $ACCESS" -H "Content-Type: application/json" \
  -d '{"name":"Cash","type":"ASSET","currency":"USD"}')
ACC1_ID=$(echo "$ACC1" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
ACC2=$(curl -s -X POST "$BASE/tenants/$TENANT_ID/accounts" -H "Authorization: Bearer $ACCESS" -H "Content-Type: application/json" \
  -d '{"name":"Sales Revenue","type":"REVENUE","currency":"USD"}')
ACC2_ID=$(echo "$ACC2" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
echo "ACC1=$ACC1_ID ACC2=$ACC2_ID"

echo "== post balanced transaction =="
IDEM_KEY=$(python3 -c "import uuid; print(uuid.uuid4())")
TX=$(curl -s -X POST "$BASE/tenants/$TENANT_ID/transactions" \
  -H "Authorization: Bearer $ACCESS" -H "Idempotency-Key: $IDEM_KEY" -H "Content-Type: application/json" \
  -d "{\"description\":\"Cash sale\",\"entries\":[{\"accountId\":\"$ACC1_ID\",\"direction\":\"DEBIT\",\"amount\":100.00,\"currency\":\"USD\"},{\"accountId\":\"$ACC2_ID\",\"direction\":\"CREDIT\",\"amount\":100.00,\"currency\":\"USD\"}]}")
echo "$TX"
TX_ID=$(echo "$TX" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

echo "== trial balance =="
curl -s "$BASE/tenants/$TENANT_ID/reports/trial-balance" -H "Authorization: Bearer $ACCESS"
echo

echo "== reverse it =="
curl -s -X POST "$BASE/tenants/$TENANT_ID/transactions/$TX_ID/reversals" \
  -H "Authorization: Bearer $ACCESS" -H "Idempotency-Key: $(python3 -c 'import uuid;print(uuid.uuid4())')" -H "Content-Type: application/json" \
  -d '{"reason":"test reversal"}'
echo
