package scrap.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import scrap.project.dto.LoginResponse;
import scrap.project.model.Customer;
import scrap.project.repository.CustomerRepository;
import scrap.project.service.CustomerService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:8080")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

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
            // Check if email already exists
            if (customerRepository.findByEmail(customer.getEmail()).isPresent()) {
                return new LoginResponse(false, null, "Email already registered");
            }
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

    // ✅ Get Leaderboard (Top 10 by Eco Points)
    @GetMapping("/leaderboard")
    public ResponseEntity<?> getLeaderboard() {
        List<Customer> topCustomers = customerRepository.findAll()
                .stream()
                .sorted((c1, c2) -> Integer.compare(c2.getEcoPoints(), c1.getEcoPoints()))
                .limit(10)
                .toList();
        return ResponseEntity.ok(topCustomers);
    }
}