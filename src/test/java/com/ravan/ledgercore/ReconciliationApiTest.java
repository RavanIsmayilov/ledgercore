package com.ravan.ledgercore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static com.ravan.ledgercore.Workspace.ok;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ApiTest
class ReconciliationApiTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private JdbcTemplate database;

    private Workspace workspace;
    private String cash;

    @BeforeEach
    void postOneTransaction() {
        workspace = new Workspace(http);
        cash = workspace.openAccount("Cash", "ASSET");
        ok(workspace.transfer(cash, workspace.openAccount("Sales", "REVENUE"), "50"));
    }

    @Test
    void healthyBooksPassTheCheck() {
        JsonNode run = check();

        assertThat(run.get("accountsChecked").asInt()).isEqualTo(2);
        assertThat(run.get("discrepancyCount").asInt()).isZero();
    }

    @Test
    void aChangedBalanceIsFoundAndRebuilt() {
        database.update("update ledger_accounts set current_debit = 45 where id = ?", UUID.fromString(cash));

        JsonNode run = check();
        assertThat(run.get("discrepancyCount").asInt()).isEqualTo(1);
        JsonNode discrepancy = workspace.get("/reconciliation-runs/" + run.get("id").asString() + "/discrepancies")
                .get("content").get(0);
        assertThat(discrepancy.get("accountId").asString()).isEqualTo(cash);
        assertThat(discrepancy.get("difference").decimalValue()).isEqualByComparingTo("5");

        ok(workspace.post("/reconciliation-runs/accounts/" + cash + "/rebuild-projection", null));
        assertThat(check().get("discrepancyCount").asInt()).isZero();
    }

    @Test
    void theDatabaseRefusesToChangePostedEntries() {
        assertThatThrownBy(() -> database.update(
                "update journal_entries set amount = 1 where account_id = ?", UUID.fromString(cash)))
                .hasMessageContaining("immutable");
    }

    private JsonNode check() {
        String today = LocalDate.now().toString();
        return ok(workspace.post("/reconciliation-runs", Map.of("periodStart", today, "periodEnd", today)));
    }
}
