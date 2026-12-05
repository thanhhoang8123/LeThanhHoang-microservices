package com.atl.shippingrequestservice;

import com.atl.shippingrequestservice.controller.AdminShippingRequestController;
import com.atl.shippingrequestservice.controller.ClientShippingRequestController;
import com.atl.shippingrequestservice.service.ShippingRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ClientShippingRequestController.class, AdminShippingRequestController.class})
@ActiveProfiles("admin-demo")
class AdminDemoShippingRequestApiTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShippingRequestService shippingRequestService;

    @Test
    void adminDemoProfileExposesReadsOnlyUnderAdminNamespace() throws Exception {
        when(shippingRequestService.search(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/admin/shipping-requests"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/shipping-requests/42"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/shipping-requests/42"))
                .andExpect(status().isNotFound());

        verify(shippingRequestService).search(isNull(), isNull(), any(Pageable.class));
        verify(shippingRequestService).getById(42L);
    }
}
