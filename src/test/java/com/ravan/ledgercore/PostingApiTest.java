package com.ravan.ledgercore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.JsonNode;

import java.util.stream.IntStream;

import static com.ravan.ledgercore.Workspace.ok;
import static org.assertj.core.api.Assertions.assertThat;

@ApiTest
class PostingApiTest {

    @Autowired
    private TestRestTemplate http;

    private Workspace workspace;
    private String cash;
    private String sales;

    @BeforeEach
    void openAccounts() {
        workspace = new Workspace(http);
        cash = workspace.openAccount("Cash", "ASSET");
        sales = workspace.openAccount("Sales", "REVENUE");
    }

    @Test
    void aBalancedTransactionMovesBothAccounts() {
        ok(workspace.transfer(cash, sales, "120.50"));

        assertThat(balance(cash)).isEqualTo("120.50");
        assertThat(balance(sales)).isEqualTo("-120.50");
    }

    @Test
    void anUnbalancedTransactionIsRefusedAndChangesNothing() {
        var response = workspace.transfer(cash, sales, "100", "99.99", "unbalanced");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(balance(cash)).isEqualTo("0.00");
    }

    @Test
    void repeatingARequestPostsItOnce() {
        String first = ok(workspace.transfer(cash, sales, "10", "10", "same-key")).get("id").asString();
        String second = ok(workspace.transfer(cash, sales, "10", "10", "same-key")).get("id").asString();

        assertThat(second).isEqualTo(first);
        assertThat(balance(cash)).isEqualTo("10.00");
        assertThat(workspace.transfer(cash, sales, "11", "11", "same-key").getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void aReversalRestoresTheBalancesAndHappensOnce() {
        String id = ok(workspace.transfer(cash, sales, "75")).get("id").asString();

        ok(workspace.reverse(id));

        assertThat(balance(cash)).isEqualTo("0.00");
        assertThat(workspace.get("/transactions/" + id).get("status").asString()).isEqualTo("REVERSED");
        assertThat(workspace.reverse(id).getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void parallelTransactionsInBothDirectionsLoseNothing() {
        IntStream.range(0, 40).parallel().forEach(i -> ok(i % 2 == 0
                ? workspace.transfer(cash, sales, "3")
                : workspace.transfer(sales, cash, "1")));

        assertThat(balance(cash)).isEqualTo("40.00");
    }

    @Test
    void transactionsCanBeFiltered() {
        String reversed = ok(workspace.transfer(cash, sales, "5", "5", "coffee_beans")).get("id").asString();
        ok(workspace.transfer(cash, sales, "6", "6", "milk"));
        ok(workspace.reverse(reversed));

        assertThat(count("/transactions")).isEqualTo(3);
        assertThat(count("/transactions?status=REVERSED")).isEqualTo(1);
        assertThat(count("/transactions?text=COFFEE_")).isEqualTo(1);
        assertThat(count("/transactions?accountId=" + cash)).isEqualTo(3);
        assertThat(count("/transactions?accountId=" + workspace.openAccount("Rent", "EXPENSE"))).isZero();
        assertThat(count("/transactions?from=2999-01-01T00:00:00Z")).isZero();
        assertThat(count("/reports/reversed-transactions")).isEqualTo(1);
    }

    @Test
    void aFrozenAccountRefusesEntriesUntilItIsUnfrozen() {
        ok(workspace.post("/accounts/" + cash + "/freeze", null));
        assertThat(workspace.transfer(cash, sales, "1").getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);

        ok(workspace.post("/accounts/" + cash + "/unfreeze", null));
        ok(workspace.transfer(cash, sales, "1"));
    }

    private String balance(String accountId) {
        JsonNode account = workspace.get("/accounts/" + accountId);
        return account.get("currentDebit").decimalValue().subtract(account.get("currentCredit").decimalValue())
                .setScale(2).toPlainString();
    }

    private long count(String resource) {
        return workspace.get(resource).get("totalElements").asLong();
    }
}
