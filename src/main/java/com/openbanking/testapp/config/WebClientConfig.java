package com.openbanking.testapp.config;

import com.openbanking.testapp.logging.OutboundLogFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.reactive.function.client.ServletOAuth2AuthorizedClientExchangeFilterFunction;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.Assert;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class WebClientConfig {

    private final OutboundLogFilter outboundLogFilter;

    @Bean
    @Profile("!prod")
    SecurityFilterChain devChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a.anyRequest().permitAll())
                .build();
    }

    @Bean
    @Profile("prod")
    SecurityFilterChain prodChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a
                        .requestMatchers(
                                "/swagger", "/swagger/**",
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/**", "/api-docs", "/api-docs.yaml",
                                "/api-docs/swagger-config",
                                "/static/openapi.yaml",
                                "/actuator/health"
                        ).permitAll()
                        .anyRequest()
                        .denyAll())
                .build();
    }

    @Bean
    @ConditionalOnMissingBean(OAuth2AuthorizedClientManager.class)
    public WebClient externalWebClientNoAuth(@Value("${external.bank.base-url}") String baseUrl) {
        Assert.hasText(baseUrl, "external.bank.base-url must be set");
        return WebClient.builder()
                .baseUrl(baseUrl)
                .filter(outboundLogFilter.asFilter())
                .codecs(c -> c.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                .build();
    }

    @Configuration
    @ConditionalOnClass(OAuth2AuthorizedClientManager.class)
    static class OAuth2Part {
        @Bean
        public OAuth2AuthorizedClientManager authorizedClientManager(
                ClientRegistrationRepository clients,
                OAuth2AuthorizedClientService clientService
        ) {
            OAuth2AuthorizedClientProvider provider = OAuth2AuthorizedClientProviderBuilder.builder()
                    .clientCredentials()
                    .build();
            var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(clients, clientService);
            manager.setAuthorizedClientProvider(provider);
            return manager;
        }

        @Bean
        public WebClient externalWebClient(
                OAuth2AuthorizedClientManager manager,
                @Value("${external.bank.base-url}") String baseUrl,
                OutboundLogFilter outboundLogFilter
        ) {
            Assert.hasText(baseUrl, "external.bank.base-url must be set");
            var oauth = new ServletOAuth2AuthorizedClientExchangeFilterFunction(manager);
            oauth.setDefaultClientRegistrationId("mockclient");
            return WebClient.builder()
                    .baseUrl(baseUrl)
                    .apply(oauth.oauth2Configuration())
                    .filter(outboundLogFilter.asFilter())
                    .codecs(c -> c.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                    .build();
        }
    }
}
