package com.real_estate.main.configs;

import com.real_estate.main.filters.AuthorizationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        http.csrf().disable().cors().disable()
                .authorizeRequests()
                .antMatchers(HttpMethod.POST, "/api/user").hasAnyAuthority("ADMIN", "HEAD")
                .antMatchers(HttpMethod.PUT, "/api/user/{id}").hasAnyAuthority("ADMIN", "HEAD")
                .antMatchers(HttpMethod.DELETE, "/api/user/{id}").hasAnyAuthority("ADMIN", "HEAD")
                .antMatchers(HttpMethod.GET, "/api/user/for-admin").hasAnyAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/api/user/realtors").hasAnyAuthority("ADMIN", "HEAD")
                .antMatchers(HttpMethod.GET, "/api/user/profile").authenticated()
                .antMatchers(HttpMethod.PUT, "/api/user/profile/update").authenticated()

                //apartment-complex
                .antMatchers(HttpMethod.POST, "/api/apartment-complex").hasAnyAuthority("ADMIN", "HEAD")
                .antMatchers(HttpMethod.PUT, "/api/apartment-complex/{id}").hasAnyAuthority("ADMIN", "HEAD")
                .antMatchers(HttpMethod.DELETE, "/api/apartment-complex/{id}").hasAuthority("ADMIN")

                //communication
                .antMatchers(HttpMethod.POST, "/api/communication").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/communication/{id}").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/communication/{id}").hasAuthority("ADMIN")

                //district
                .antMatchers(HttpMethod.POST, "/api/district").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/district/{id}").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/district/{id}").hasAuthority("ADMIN")

                //real-estate/adv
                .antMatchers(HttpMethod.POST, "/api/real-estate/adv").authenticated()
                .antMatchers(HttpMethod.DELETE, "/api/real-estate/adv/{id}").authenticated()
                .antMatchers(HttpMethod.GET, "/api/real-estate/adv/{id}").authenticated()
                .antMatchers(HttpMethod.GET, "/api/real-estate/adv").authenticated()
                .antMatchers(HttpMethod.GET, "/api/real-estate/adv/my").authenticated()

                //real-estate
                .antMatchers(HttpMethod.POST, "/api/real-estate").authenticated()
                .antMatchers(HttpMethod.PUT, "/api/real-estate/{id}").authenticated()
                .antMatchers(HttpMethod.DELETE, "/api/real-estate/{id}").authenticated()
                .antMatchers(HttpMethod.DELETE, "/api/real-estate/{id}/del").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.GET, "/api/real-estate/{id}/spec").authenticated()
                .antMatchers(HttpMethod.PUT, "/api/real-estate/{id}/resume").authenticated()
                .antMatchers(HttpMethod.GET, "/api/real-estate/my").hasAnyAuthority("HEAD", "AGENT")
                .antMatchers(HttpMethod.DELETE, "/api/real-estate/communication/{id}").hasAnyAuthority("HEAD", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/real-estate/image").authenticated()
                .antMatchers(HttpMethod.GET, "/api/real-estate/histories").hasAnyAuthority("HEAD", "ADMIN")

                //series
                .antMatchers(HttpMethod.POST, "/api/series").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/series/{id}").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/series/{id}").hasAuthority("ADMIN")

                //subDistrict
                .antMatchers(HttpMethod.POST, "/api/sub-district").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/sub-district/{id}").hasAuthority("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/sub-district/{id}").hasAuthority("ADMIN")

                .anyRequest().permitAll()

                .and()
                .addFilterBefore(new AuthorizationFilter(), UsernamePasswordAuthenticationFilter.class)
                .logout();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }

    @Bean
    @Override
    protected AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }
}