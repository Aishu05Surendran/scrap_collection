package scrap.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scrap.project.dto.LoginResponse;
import scrap.project.model.Customer;
import scrap.project.service.CustomerService;

import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:8080")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    // ✅ Login
    @PostMapping("/login")
    public LoginResponse login(@RequestBody Customer login) {
        Customer customer = customerService.login(login.getEmail(), login.getPassword());
        if (customer != null) {
            return new LoginResponse(true, customer.getId(), "Login successful");
        } else {
            return new LoginResponse(false, null, "Invalid email or password");
        }
    }

    // ✅ Register new customer
    @PostMapping("/register")
    public LoginResponse register(@RequestBody Customer customer) {
        try {
            Customer saved = customerService.save(customer);
            return new LoginResponse(true, saved.getId(), "Registration successful");
        } catch (Exception e) {
            return new LoginResponse(false, null, "Registration failed: " + e.getMessage());
        }
    }

    // ✅ Fetch profile
    @GetMapping("/{id}")
    public Customer getCustomer(@PathVariable Long id) {
        return customerService.findById(id);
    }

    // ✅ Redeem points
    @PostMapping("/redeem")
    public LoginResponse redeem(@RequestBody Map<String, Long> body) {
        Long id = body.get("customerId");
        String message = customerService.redeem(id);
        boolean success = message.contains("successfully");
        return new LoginResponse(success, id, message);
    }
}
