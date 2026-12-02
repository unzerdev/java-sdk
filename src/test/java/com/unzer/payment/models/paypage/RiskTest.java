package com.unzer.payment.models.paypage;

import com.google.gson.JsonObject;
import com.unzer.payment.communication.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiskTest {

    private final JsonParser jsonParser = new JsonParser();

    @Test
    void defaultRiskOmitsConfirmedAmount() {
        Risk risk = new Risk();

        assertEquals(0.0, risk.getConfirmedAmount(), "unset confirmedAmount reads as the 0.0 default");
        assertFalse(jsonParser.toJson(risk).contains("confirmedAmount"),
                "confirmedAmount must not be serialized when it was never set");
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 100.0, -5.0})
    void confirmedAmountIsSerializedWhenSet(double amount) {
        Risk risk = new Risk();
        risk.setConfirmedAmount(amount);

        JsonObject json = com.google.gson.JsonParser.parseString(jsonParser.toJson(risk)).getAsJsonObject();
        assertTrue(json.has("confirmedAmount"),
                "confirmedAmount must be serialized once explicitly set, including 0.0");
        assertEquals(amount, json.get("confirmedAmount").getAsDouble(),
                "serialized confirmedAmount must equal the set value");
    }
}
