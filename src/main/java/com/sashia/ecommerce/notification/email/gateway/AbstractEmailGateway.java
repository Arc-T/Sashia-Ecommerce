package com.sashia.ecommerce.notification.email.gateway;

import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractEmailGateway implements EmailGateway {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private static String maskEmail(String email) {
        if (email == null) {
            return "***";
        }
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at);
    }

    @Override
    public final EmailSendResult send(EmailSendRequest request) {
        long started = System.currentTimeMillis();
        log.info("[{}] email send start | to={}", type(), maskEmail(request.to()));

        try {
            EmailSendResult result = doSend(request);
            long elapsed = System.currentTimeMillis() - started;
            if (result.successful()) {
                log.info("[{}] email send success | to={} messageId={} durationMs={}",
                        type(), maskEmail(request.to()), result.messageId(), elapsed);
            } else {
                log.warn("[{}] email send rejected | to={} error={} durationMs={}",
                        type(), maskEmail(request.to()), result.errorMessage(), elapsed);
            }
            return result;
        } catch (Exception e) {
            log.error("[{}] email send failed | to={} durationMs={} reason={}",
                    type(), maskEmail(request.to()), System.currentTimeMillis() - started, e.getMessage(), e);
            throw e;
        }
    }

    protected abstract EmailSendResult doSend(EmailSendRequest request);

    protected Logger logger() {
        return log;
    }

}
