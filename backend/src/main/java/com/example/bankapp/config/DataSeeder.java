package com.example.bankapp.config;

import com.example.bankapp.entities.AppRole;
import com.example.bankapp.entities.AppUser;
import com.example.bankapp.entities.CurrentAccount;
import com.example.bankapp.entities.Customer;
import com.example.bankapp.entities.SavingAccount;
import com.example.bankapp.repositories.AppRoleRepository;
import com.example.bankapp.repositories.AppUserRepository;
import com.example.bankapp.repositories.BankAccountRepository;
import com.example.bankapp.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * @author Chahrazad KHATIRI
 * Jeu de données de démo : rôles, utilisateur admin, quelques clients et comptes.
 * Ne s'exécute que si la base est vide (utile avec ddl-auto=create-drop).
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AppRoleRepository roleRepository;
    private final AppUserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        AppRole adminRole = roleRepository.save(new AppRole(null, "ADMIN"));
        AppRole userRole = roleRepository.save(new AppRole(null, "USER"));

        userRepository.save(new AppUser(null, "admin", passwordEncoder.encode("admin123"),
                "admin@bankapp.ma", List.of(adminRole, userRole)));
        userRepository.save(new AppUser(null, "user1", passwordEncoder.encode("user123"),
                "user1@bankapp.ma", List.of(userRole)));

        Customer customer1 = customerRepository.save(Customer.builder()
                .firstName("Chahrazad").lastName("KHATIRI").email("chahrazad.khatiri@bankapp.ma").build());
        Customer customer2 = customerRepository.save(Customer.builder()
                .firstName("Youssef").lastName("Amrani").email("youssef.amrani@bankapp.ma").build());

        bankAccountRepository.save(CurrentAccount.builder()
                .accountId("BA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .balance(5000).overDraft(1000).customer(customer1).build());
        bankAccountRepository.save(SavingAccount.builder()
                .accountId("BA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .balance(12000).interestRate(2.5).customer(customer2).build());
    }
}
