package com.atl.shippingrequestservice;

import com.atl.shippingrequestservice.controller.AdminShippingRequestController;
import com.atl.shippingrequestservice.controller.ClientShippingRequestController;
import com.atl.shippingrequestservice.config.ClientCorsConfiguration;
import com.atl.shippingrequestservice.dto.response.ShippingRequestResponse;
import com.atl.shippingrequestservice.entity.ShippingRequestStatus;
import com.atl.shippingrequestservice.service.ShippingRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ClientShippingRequestController.class, AdminShippingRequestController.class})
@Import(ClientCorsConfiguration.class)
@ActiveProfiles("client-api-test")
class ClientShippingRequestApiTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShippingRequestService shippingRequestService;

    @Test
    void clientCanCreateRequestAndReceiveImmediateResponse() throws Exception {
        Instant now = Instant.parse("2026-12-04T10:00:00Z");
        when(shippingRequestService.create(any())).thenReturn(new ShippingRequestResponse(
                99L,
                "SR-TEST-99",
                1L,
                "Nguyen Van A",
                "0901111111",
                "123 Nguyen Trai, TP.HCM",
                "Tran Thi B",
                "0902222222",
                "456 Le Duan, Ha Noi",
                null,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                ShippingRequestStatus.SUBMITTED,
                null,
                null,
                now,
                now,
                List.of()
        ));

        mockMvc.perform(post("/api/v1/shipping-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "senderName": "Nguyen Van A",
                                  "senderPhone": "0901111111",
                                  "senderAddress": "123 Nguyen Trai, TP.HCM",
                                  "receiverName": "Tran Thi B",
                                  "receiverPhone": "0902222222",
                                  "receiverAddress": "456 Le Duan, Ha Noi",
                                  "note": "Giao gio hanh chinh",
                                  "declaredValue": 1000000,
                                  "codAmount": 500000,
                                  "estimatedFee": 35000,
                                  "saveAsDraft": false,
                                  "parcels": [
                                    {
                                      "description": "Thung quan ao",
                                      "quantity": 1,
                                      "weightGram": 500,
                                      "lengthCm": 30,
                                      "widthCm": 20,
                                      "heightCm": 15
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("\"id\":99")));

        verify(shippingRequestService).create(any());
    }

    @Test
    void directClientReadsAreNotMappedWithoutAdminDemoProfile() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-requests"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(get("/api/v1/shipping-requests/42"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/admin/shipping-requests"))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/shipping-requests/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/shipping-requests/42"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/admin/shipping-requests"))
                .andExpect(status().isNotFound());
    }

    @Test
    void clientCorsAllowsOnlyConfiguredOriginAndPost() throws Exception {
        mockMvc.perform(options("/api/v1/shipping-requests")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, containsString("POST")))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));

        mockMvc.perform(options("/api/v1/shipping-requests")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden());

        mockMvc.perform(options("/api/v1/shipping-requests")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5174")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }

}
