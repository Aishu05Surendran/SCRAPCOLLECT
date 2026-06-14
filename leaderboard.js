package scrap.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import scrap.project.model.Customer;
import scrap.project.model.Scrap;
import scrap.project.repository.CustomerRepository;
import scrap.project.repository.ScrapRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ScrapRepository scrapRepository;

    // ✅ Register or update customer
    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }

    // ✅ Login
    public Customer login(String email, String password) {
        if (email == null || password == null) return null;

        return customerRepository.findByEmail(email.trim())
                .filter(c -> c.getPassword() != null && c.getPassword().trim().equals(password.trim()))
                .orElse(null);
    }

    // ✅ Find customer by ID
    public Customer findById(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    // ✅ Wrapper for consistency
    public Customer getCustomerById(Long id) {
        return findById(id);
    }

    // ✅ Submit scrap (adds eco-points)
    public Scrap submitScrap(Scrap scrap) {
        if (scrap == null || scrap.getCustomer() == null) return null;

        Customer customer = scrap.getCustomer();

        // Reward eco-points based on weight
        int points = (int) (scrap.getWeight() * 10);
        customer.setEcoPoints(customer.getEcoPoints() + points);
        customerRepository.save(customer);

        scrap.setStatus("PENDING");
        return scrapRepository.save(scrap);
    }

    // ✅ Fetch all scraps by customer
    public List<Scrap> getCustomerScraps(Long customerId) {
        return scrapRepository.findByCustomerId(customerId);
    }

    // ✅ Redeem eco points
    public String redeem(Long customerId) {
        Optional<Customer> opt = customerRepository.findById(customerId);
        if (opt.isEmpty()) return "Customer not found.";

        Customer c = opt.get();
        if (c.getEcoPoints() >= 100) {
            c.setEcoPoints(c.getEcoPoints() - 100);
            customerRepository.save(c);
            return "Redeemed ₹100 successfully!";
        }
        return "Not enough points to redeem.";
    }
}
