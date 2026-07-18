package com.example.Library.security;

import com.example.Library.entity.Borrower;
import com.example.Library.repository.BorrowerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final BorrowerRepository borrowerRepository;

    public CustomUserDetailsService(BorrowerRepository borrowerRepository) {
        this.borrowerRepository = borrowerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Borrower borrower = borrowerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Borrower not found with email: " + email));
        return UserPrincipal.create(borrower);
    }
}
