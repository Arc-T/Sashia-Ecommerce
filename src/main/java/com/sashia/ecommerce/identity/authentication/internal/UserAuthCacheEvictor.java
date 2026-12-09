package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.user.dto.UserUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
class UserAuthCacheEvictor {

    private final UserAuthCache userAuthCache;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    void on(UserUpdatedEvent event) {
        userAuthCache.evictUser(event.phone(), event.email());
        if (event.previousPhone() != null || event.previousEmail() != null) {
            userAuthCache.evictUser(event.previousPhone(), event.previousEmail());
        }
    }

}
