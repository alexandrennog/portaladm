package portaladm_backend_api.DTO;

import java.time.LocalDate;
import java.util.UUID;

import portaladm_backend_api.dateBase.Model.Customer;

public record CustomerResponse(UUID id, String name, String city, String contact, String email, LocalDate since) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getCity(), customer.getContact(),
                customer.getEmail(), customer.getSince());
    }
}
