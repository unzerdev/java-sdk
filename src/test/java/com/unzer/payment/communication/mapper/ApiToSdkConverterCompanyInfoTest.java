package com.unzer.payment.communication.mapper;

import com.google.gson.annotations.SerializedName;
import com.unzer.payment.CompanyInfo;
import com.unzer.payment.CompanyInfo.CompanyType;
import com.unzer.payment.Customer;
import com.unzer.payment.communication.JsonParser;
import com.unzer.payment.communication.json.ApiCustomer;
import com.unzer.payment.communication.json.JsonCompanyInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that {@link CompanyInfo#getCompanyType()} survives the SDK&lt;-&gt;API mapping in both
 * directions. The field was declared on the model and the DTO but never wired through the mapper,
 * so it was silently dropped from every customer request.
 */
class ApiToSdkConverterCompanyInfoTest {

    private final ApiToSdkConverter converter = new ApiToSdkConverter();
    private final JsonParser jsonParser = new JsonParser();

    @ParameterizedTest
    @EnumSource(CompanyType.class)
    void mapsCompanyTypeForRegisteredCustomer(CompanyType companyType) {
        ApiCustomer apiCustomer = converter.map(registeredCustomer(companyType));

        assertEquals(companyType, apiCustomer.getCompanyInfo().getCompanyType());
    }

    @ParameterizedTest
    @EnumSource(CompanyType.class)
    void mapsCompanyTypeForUnregisteredCustomer(CompanyType companyType) {
        ApiCustomer apiCustomer = converter.map(unregisteredCustomer(companyType));

        assertEquals(companyType, apiCustomer.getCompanyInfo().getCompanyType());
    }

    @ParameterizedTest
    @EnumSource(CompanyType.class)
    void serializesCompanyTypeIntoApiPayload(CompanyType companyType) throws NoSuchFieldException {
        String payload = jsonParser.toJson(converter.map(registeredCustomer(companyType)));

        assertTrue(payload.contains("\"companyType\""),
                "companyType key missing from payload: " + payload);
        assertTrue(payload.contains("\"" + wireValue(companyType) + "\""),
                "companyType value missing from payload: " + payload);
    }

    @ParameterizedTest
    @EnumSource(CompanyType.class)
    void preservesCompanyTypeOnRoundTrip(CompanyType companyType) {
        ApiCustomer apiCustomer = converter.map(registeredCustomer(companyType));

        Customer mapped = converter.mapToBusinessObject(apiCustomer, new Customer("", ""));

        assertEquals(companyType, mapped.getCompanyInfo().getCompanyType());
    }

    @ParameterizedTest
    @EnumSource(CompanyType.class)
    void mapsCompanyTypeOnlyResponse(CompanyType companyType) {
        JsonCompanyInfo src = new JsonCompanyInfo();
        src.setCompanyType(companyType);
        ApiCustomer apiCustomer = new ApiCustomer();
        apiCustomer.setCompanyInfo(src);

        Customer mapped = converter.mapToBusinessObject(apiCustomer, new Customer("", ""));

        assertNotNull(mapped.getCompanyInfo(),
                "companyType-only response must not collapse to null company info");
        assertEquals(companyType, mapped.getCompanyInfo().getCompanyType());
    }

    @Test
    void omitsCompanyTypeWhenNotSet() {
        Customer customer = new Customer("Unzer E-Com GmbH");
        customer.setCompanyInfo(new CompanyInfo().setCommercialRegisterNumber("HRB337681 MANNHEIM"));

        ApiCustomer apiCustomer = converter.map(customer);

        assertNull(apiCustomer.getCompanyInfo().getCompanyType());
        assertFalse(jsonParser.toJson(apiCustomer).contains("companyType"));
    }

    @Test
    void mapsNoCompanyInfoWhenAbsent() {
        ApiCustomer apiCustomer = converter.map(new Customer("Max", "Mustermann"));

        assertNull(apiCustomer.getCompanyInfo());
    }

    private Customer registeredCustomer(CompanyType companyType) {
        Customer customer = new Customer("Unzer E-Com GmbH");
        customer.setCompanyInfo(companyInfo(companyType));
        return customer;
    }

    private Customer unregisteredCustomer(CompanyType companyType) {
        Customer customer = new Customer("Max", "Mustermann");
        customer.setCompanyInfo(companyInfo(companyType));
        return customer;
    }

    private CompanyInfo companyInfo(CompanyType companyType) {
        return new CompanyInfo()
                .setCommercialRegisterNumber("HRB337681 MANNHEIM")
                .setCompanyType(companyType);
    }

    private String wireValue(CompanyType companyType) throws NoSuchFieldException {
        return CompanyType.class.getField(companyType.name())
                .getAnnotation(SerializedName.class)
                .value();
    }
}
