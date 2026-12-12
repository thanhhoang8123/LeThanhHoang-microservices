package com.atl.shippingrequestservice.messaging.outbox;

import com.atl.shippingrequestservice.entity.ShippingRequest;
import com.atl.shippingrequestservice.messaging.MessagingContract;
import com.atl.contract.shipping.ShippingRequestAcceptedEvent;
import org.springframework.stereotype.Service;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import tools.jackson.databind.json.JsonMapper;
import java.util.UUID;

@Service
public class ShippingRequestOutboxService {
    private final OutboxEventRepository repository;
    private final JsonMapper jsonMapper = JsonMapper.builder().findAndAddModules().build();
    private final Environment environment;

    public ShippingRequestOutboxService(OutboxEventRepository repository, Environment environment) {
        this.repository = repository;
        this.environment = environment;
    }

    public void queueAccepted(ShippingRequest request) {
        if (!environment.acceptsProfiles(Profiles.of("lab4-demo"))) return;
        UUID eventId = UUID.randomUUID();
        var parcels = request.getParcels().stream()
                .map(parcel -> new ShippingRequestAcceptedEvent.Parcel(
                        parcel.getDescription(), parcel.getQuantity(), parcel.getWeightGram(),
                        parcel.getLengthCm(), parcel.getWidthCm(), parcel.getHeightCm()))
                .toList();
        var event = new ShippingRequestAcceptedEvent(
                eventId, request.getId(), request.getRequestCode(), java.time.Instant.now(),
                request.getCustomerId(), request.getSenderName(), request.getSenderPhone(), request.getSenderAddress(),
                request.getReceiverName(), request.getReceiverPhone(), request.getReceiverAddress(),
                request.getDeclaredValue(), request.getCodAmount(), request.getEstimatedFee(), parcels);
        repository.save(new OutboxEvent(
                eventId.toString(),
                MessagingContract.SHIPPING_REQUEST_ACCEPTED,
                request.getId().toString(),
                jsonMapper.writeValueAsString(event)));
    }
}
