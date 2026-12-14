package com.unzer.payment.models.paypage;

import com.unzer.payment.models.WeroEventDependentPayment;
import lombok.Data;

@Data
public class PaymentMethodConfig {
    private Boolean enabled;
    private Integer order;

    // Type specific configs.
    private String label; // paylater types only.

    private Boolean credentialOnFile = null; // card only.
    /** Card only. Set to {@code false} to show an optional CVC field for MOTO (card-not-present) payments. */
    private Boolean hideCvc = null;
    private String exemption; // card only.

    private WeroEventDependentPayment eventDependentPayment; // wero only

    public PaymentMethodConfig(boolean enabled, Integer order) {
        this.enabled = enabled;
        this.order = order;
    }

    public PaymentMethodConfig(boolean enabled) {
        this.enabled = enabled;
    }
}
