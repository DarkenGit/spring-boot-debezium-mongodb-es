package com.bwgjoseph.springbootdebeziummongodbes.mongo;

import java.util.List;

import org.springframework.boot.autoconfigure.domain.EntityScanner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.annotation.Persistent;
import org.springframework.data.mongodb.MongoManagedTypes;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

@Configuration(proxyBeanMethods = false)
public class MongoConfig {
    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(List.of(
            new MongoPartialLocalDateWriter(),
            new MongoPartialLocalDateReader()));
    }

    // https://stackoverflow.com/a/74431949
    @Bean
    public MongoManagedTypes mongoManagedTypes() {
        return MongoManagedTypes.from(InternalSource.class, ExternalSource.class);
    }
}
