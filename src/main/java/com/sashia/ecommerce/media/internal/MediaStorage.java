package com.sashia.ecommerce.media.internal;

import org.springframework.core.io.Resource;

import java.io.InputStream;

interface MediaStorage {

    void store(String key, InputStream content);

    Resource load(String key);

    void delete(String key);

}
