package com.brasilemdados.brasilemdados_api.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/** Liga o cache em memoria (Caffeine). Os dados so mudam quando o ETL roda, entao o cache e seguro. */
@Configuration
@EnableCaching
public class CacheConfig {
}
