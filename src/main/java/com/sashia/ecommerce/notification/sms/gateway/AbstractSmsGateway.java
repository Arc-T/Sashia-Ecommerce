package com.sashia.ecommerce.notification.sms.gateway;

import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendRequest;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractSmsGateway implements SmsGateway {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7)
            return "***";
        return phone.substring(0, 4) + "****" + phone.substring(phone.length() - 3);
    }

    @Override
    public final SmsSendResult send(SmsSendRequest request) {
        long started = System.currentTimeMillis();
        log.info("[{}] sms send start | to={}", type(), maskPhone(request.to()));

        try {
            SmsSendResult result = doSend(request);
            long elapsed = System.currentTimeMillis() - started;
            if (result.successful()) {
                log.info("[{}] sms send success | to={} messageId={} durationMs={}",
                        type(), maskPhone(request.to()), result.messageId(), elapsed);
            } else {
                log.warn("[{}] sms send rejected | to={} error={} durationMs={}",
                        type(), maskPhone(request.to()), result.errorMessage(), elapsed);
            }
            return result;
        } catch (Exception e) {
            log.error("[{}] sms send failed | to={} durationMs={} reason={}",
                    type(), maskPhone(request.to()), System.currentTimeMillis() - started, e.getMessage(), e);
            throw e;
        }
    }

    protected abstract SmsSendResult doSend(SmsSendRequest request);

    protected Logger logger() {
        return log;
    }

}
