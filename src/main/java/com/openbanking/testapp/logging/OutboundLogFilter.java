package com.openbanking.testapp.logging;


import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class OutboundLogFilter {
    public ExchangeFilterFunction asFilter() {
        return (request, next) -> {
            String reqId = MDC.get(MdcKeys.REQ_ID);
            ClientRequest.Builder builder = ClientRequest.from(request);
            if (reqId != null) {
                builder.headers(h -> h.set("X-Request-ID", reqId));
            }
            long t0 = System.currentTimeMillis();
            return next.exchange(builder.build()).doOnSuccess(resp -> {
                long dur = System.currentTimeMillis() - t0;
                log.info("to={} {} status={} durMs={}", request.method(), request.url(), resp.statusCode().value(), dur);
            });
        };
    }
}