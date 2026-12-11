
package com.dns;

import java.util.concurrent.ConcurrentHashMap;

public class DNSCache {

    private static class CacheEntry {
        String ipAddress;
        long expiryTime;

        CacheEntry(String ipAddress, long ttlSeconds) {
            this.ipAddress = ipAddress;
            this.expiryTime =
                    System.currentTimeMillis() + (ttlSeconds * 1000);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    private final ConcurrentHashMap<String, CacheEntry> cache =
            new ConcurrentHashMap<>();

    public void add(String domain, String ipAddress, long ttlSeconds) {
        cache.put(domain, new CacheEntry(ipAddress, ttlSeconds));
    }

    public String get(String domain) {
        CacheEntry entry = cache.get(domain);

        if (entry == null) {
            return null;
        }

        if (entry.isExpired()) {
            cache.remove(domain);
            return null;
        }

        return entry.ipAddress;
    }

    public void displayCache() {
        System.out.println("Current DNS Cache:");

        cache.forEach((domain, entry) -> {
            if (!entry.isExpired()) {
                System.out.println(domain + " -> " + entry.ipAddress);
            }
        });
    }
}
