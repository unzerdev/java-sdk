package com.unzer.payment.business;


import com.unzer.payment.CompanyInfo;
import com.unzer.payment.Customer;
import com.unzer.payment.PaymentException;
import com.unzer.payment.communication.HttpCommunicationException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.text.ParseException;

import static com.unzer.payment.util.Uuid.generateUuid;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BusinessCustomerTest extends AbstractPaymentTest {


    @Test
    void testCreateRegisteredBusinessCustomer() {
        Customer customer = getUnzer().createCustomer(getRegisterdMinimumBusinessCustomer());
        assertNotNull(customer);
        assertNotNull(customer.getId());
        assertCustomerEquals(getRegisterdMinimumBusinessCustomer(), customer);
    }

    @Test
    void testCreateRegisteredMaximumBusinessCustomer() throws HttpCommunicationException, ParseException {
        Customer maxCustomer = getRegisterdMaximumBusinessCustomer(generateUuid());
        Customer customer = getUnzer().createCustomer(maxCustomer);
        assertNotNull(customer);
        assertNotNull(customer.getId());
        assertCustomerEquals(maxCustomer, customer);
    }

    @Test
    void testFetchRegisteredMaximumBusinessCustomer() throws HttpCommunicationException, ParseException {
        Customer customer = getRegisterdMaximumBusinessCustomer(generateUuid());
        customer = getUnzer().createCustomer(customer);
        assertNotNull(customer);
        assertNotNull(customer.getId());

        Customer fetchedCustomer = getUnzer().fetchCustomer(customer.getId());
        assertCustomerEquals(customer, fetchedCustomer);
    }

    @Test
    void testCreateAndFetchRegisteredBusinessCustomerWithAllFields()
            throws HttpCommunicationException, ParseException {
        Customer expected = getRegisterdMaximumBusinessCustomer(generateUuid());
        expected.getCompanyInfo().setCompanyType(CompanyInfo.CompanyType.COMPANY);
        expected.getBillingAddress().setCompany("Unzer E-Com GmbH");

        Customer createdCustomer = getUnzer().createCustomer(expected);
        assertNotNull(createdCustomer.getId());
        assertFullBusinessCustomerEquals(expected, createdCustomer);

        Customer fetchedCustomer = getUnzer().fetchCustomer(createdCustomer.getId());
        assertFullBusinessCustomerEquals(expected, fetchedCustomer);
    }

    private void assertFullBusinessCustomerEquals(Customer expected, Customer actual) {
        assertCustomerEquals(expected, actual);
        assertEquals(expected.getCompany(), actual.getCompany());
        assertEquals(expected.getSalutation(), actual.getSalutation());
        assertEquals(expected.getLanguage(), actual.getLanguage());
        assertEquals(expected.getCompanyInfo().getCompanyType(),
                actual.getCompanyInfo().getCompanyType());
        assertEquals(expected.getBillingAddress().getCompany(),
                actual.getBillingAddress().getCompany());
    }

    @Test
    @Disabled("Bug https://heidelpay.atlassian.net/browse/AHC-1644")
    public void testCreateUnRegisteredBusinessCustomer() throws HttpCommunicationException, ParseException {
        Customer customer = getUnzer().createCustomer(getUnRegisterdMinimumBusinessCustomer());
        assertNotNull(customer);
        assertNotNull(customer.getId());
        assertCustomerEquals(getRegisterdMinimumBusinessCustomer(), customer);
    }

    @Test
    @Disabled("Bug https://heidelpay.atlassian.net/browse/AHC-1644")
    public void testCreateUnRegisteredMaximumBusinessCustomer() throws HttpCommunicationException, ParseException {
        Customer maxCustomer = getUnRegisterdMaximumBusinessCustomer();
        Customer customer = getUnzer().createCustomer(maxCustomer);
        assertNotNull(customer);
        assertNotNull(customer.getId());
        assertCustomerEquals(maxCustomer, customer);
    }

    @Test
    @Disabled("Bug https://heidelpay.atlassian.net/browse/AHC-1644")
    public void testFetchUnRegisteredMaximumBusinessCustomer() throws HttpCommunicationException, ParseException {
        Customer customer = getUnRegisterdMaximumBusinessCustomer();
        customer = getUnzer().createCustomer(customer);
        assertNotNull(customer);
        assertNotNull(customer.getId());

        Customer fetchedCustomer = getUnzer().fetchCustomer(customer.getId());
        assertCustomerEquals(customer, fetchedCustomer);
    }

    @Test
    void testUpdateCustomer() throws HttpCommunicationException, ParseException {
        Customer customer = getUnzer().createCustomer(getRegisterdMaximumBusinessCustomer(generateUuid()));
        assertNotNull(customer);
        assertNotNull(customer.getId());
        Customer customerToUpdate = new Customer("Unzer E-Com GmbH");
        CompanyInfo company = getRegisteredCompanyInfo();
        company.setCommercialRegisterNumber("ABC993448 DÜSSELDORF");
        customerToUpdate.setCompanyInfo(company);
        Customer updatedCustomer = getUnzer().updateCustomer(customer.getId(), customerToUpdate);
        assertEquals("Unzer E-Com GmbH", updatedCustomer.getCompany());
        Customer fetchedCustomer = getUnzer().fetchCustomer(customer.getId());
        assertEquals("Unzer E-Com GmbH", fetchedCustomer.getCompany());
        assertEquals("ABC993448 DÜSSELDORF", fetchedCustomer.getCompanyInfo().getCommercialRegisterNumber());
    }

    @Test
    void testDeleteCustomer() throws HttpCommunicationException, ParseException {
        Customer customer = getUnzer().createCustomer(getRegisterdMaximumBusinessCustomer(generateUuid()));
        assertNotNull(customer);
        assertNotNull(customer.getId());
        getUnzer().deleteCustomer(customer.getId());
        assertThrows(PaymentException.class, () -> {
            getUnzer().fetchCustomer(customer.getId());
        });
    }

}
