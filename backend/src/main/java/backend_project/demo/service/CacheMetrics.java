package backend_project.demo.service;

import java.lang.reflect.Method;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Component
public class CacheMetrics {

    private final CacheManager cacheManager;
    private final RecipeCacheKeyGenerator keyGenerator;

    public CacheMetrics(
            CacheManager cacheManager,
            RecipeCacheKeyGenerator keyGenerator) {
        this.cacheManager = cacheManager;
        this.keyGenerator = keyGenerator;
    }

    public boolean contains(Object target, Method method, Object... params){
        Cache cache = cacheManager.getCache("recipes");

        if (cache == null) {
            return false;
        }

        Object key = keyGenerator.generate(target, method, params);
        return cache.get(key) != null;
    }
}