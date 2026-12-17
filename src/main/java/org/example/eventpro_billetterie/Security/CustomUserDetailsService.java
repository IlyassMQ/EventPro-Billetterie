
package org.example.eventpro_billetterie.Security;

import lombok.RequiredArgsConstructor;
import org.example.eventpro_billetterie.Entity.User;
import org.example.eventpro_billetterie.Repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String userName)
            throws UsernameNotFoundException {

        User user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: "));
        return new CustomUserDetails(user);
    }
}
