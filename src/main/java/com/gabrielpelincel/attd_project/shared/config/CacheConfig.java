package com.gabrielpelincel.attd_project.shared.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração de cache em memória para otimização de consultas críticas (RNF01: <= 2s p95 com 300 usuários)
 * mantendo baixa complexidade e custo operacional para equipe reduzida (RNF05).
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_CLASSIFICACOES = "classificacoesCompetencia";

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(CACHE_CLASSIFICACOES);
    }
}
