package com.hyperlocal.app.common.network.mock;

import com.hyperlocal.app.auth.domain.model.UserRole;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory stand-in for a backend user table. Lets the mock API layer
 * support a believable register -> login -> refresh flow without a real
 * server. Not thread-safety-critical for a demo, but ConcurrentHashMap
 * costs nothing and avoids surprises if called from multiple threads.
 *
 * Seeded with one customer and one provider account so the app is
 * demoable immediately without first registering.
 */
public class MockUserStore {

    public static class StoredUser {
        public String id;
        public String name;
        public String email;
        public String phone;
        public String password; // plaintext only because this is a mock; never do this for real
        public UserRole role;
        public String profileImageUrl;
        public float rating;
        public String refreshToken;
    }

    private static final MockUserStore INSTANCE = new MockUserStore();

    private final Map<String, StoredUser> usersByEmail = new ConcurrentHashMap<>();
    private final Map<String, StoredUser> usersByRefreshToken = new ConcurrentHashMap<>();

    public static MockUserStore getInstance() {
        return INSTANCE;
    }

    private MockUserStore() {
        seedDemoAccounts();
    }

    private void seedDemoAccounts() {
        StoredUser customer = new StoredUser();
        customer.id = "demo-customer-1";
        customer.name = "Asha Verma";
        customer.email = "customer@demo.com";
        customer.phone = "9876543210";
        customer.password = "password123";
        customer.role = UserRole.CUSTOMER;
        customer.profileImageUrl = null;
        customer.rating = 4.6f;
        usersByEmail.put(customer.email.toLowerCase(), customer);

        StoredUser provider = new StoredUser();
        provider.id = "demo-provider-1";
        provider.name = "Ramesh Kumar";
        provider.email = "provider@demo.com";
        provider.phone = "9876500000";
        provider.password = "password123";
        provider.role = UserRole.PROVIDER;
        provider.profileImageUrl = null;
        provider.rating = 4.8f;
        usersByEmail.put(provider.email.toLowerCase(), provider);
    }

    public synchronized StoredUser findByEmail(String email) {
        return usersByEmail.get(email.toLowerCase());
    }

    public synchronized boolean emailExists(String email) {
        return usersByEmail.containsKey(email.toLowerCase());
    }

    public synchronized StoredUser createUser(String name, String email, String phone,
                                               String password, UserRole role) {
        StoredUser user = new StoredUser();
        user.id = UUID.randomUUID().toString();
        user.name = name;
        user.email = email;
        user.phone = phone;
        user.password = password;
        user.role = role;
        user.profileImageUrl = null;
        user.rating = 0f;
        usersByEmail.put(email.toLowerCase(), user);
        return user;
    }

    public synchronized String issueRefreshToken(StoredUser user) {
        String token = "mock-refresh-" + UUID.randomUUID();
        user.refreshToken = token;
        usersByRefreshToken.put(token, user);
        return token;
    }

    public synchronized StoredUser findByRefreshToken(String refreshToken) {
        return usersByRefreshToken.get(refreshToken);
    }
}
