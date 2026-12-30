package io.github.higur.helpdesk.security.service;

import io.github.higur.helpdesk.domain.IdentityNormalizer;

import io.github.higur.helpdesk.domain.mapping.PersonMapper;
import io.github.higur.helpdesk.repository.PersonRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final PersonRepository personRepository;

    private final PersonMapper mapper;

    public CustomUserDetailsService(PersonRepository personRepository, PersonMapper mapper) {
        this.personRepository = personRepository;
        this.mapper = mapper;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return personRepository.findByEmail(IdentityNormalizer.email(email))
                .map(person -> mapper.toCustomUserDetails(person))
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
    }
}
