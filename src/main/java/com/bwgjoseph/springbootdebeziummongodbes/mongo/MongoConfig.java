package com.bwgjoseph.springbootdebeziummongodbes.mongo;

import java.util.List;

import org.springframework.boot.autoconfigure.domain.EntityScanner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.annotation.Persistent;
import org.springframework.data.annotation.TypeAlias;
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
    public MongoManagedTypes mongoManagedTypes(ApplicationContext applicationContext) throws ClassNotFoundException {
        // set manually
        // return MongoManagedTypes.from(InternalSource.class, ExternalSource.class);
        // set by scanning class via annotation (@Persistent, @TypeAlias)
        return MongoManagedTypes.fromIterable(new EntityScanner(applicationContext).scan(TypeAlias.class));
    }
}
