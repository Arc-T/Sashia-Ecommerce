package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.dto.LoginType;

interface OtpSender {

    LoginType channel();

    void send(String destination, String code, long ttlSeconds);

}
