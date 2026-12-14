package com.example.analizator.service;

import com.example.analizator.database.InMemoryUserRepository;
import com.example.analizator.database.UserRepository;
import com.example.analizator.model.UserProfile;
import javafx.collections.ObservableList;

import java.util.prefs.Preferences;

public final class UserSessionStore {

    private static final String KEY_ACTIVE_USER_ID = "active_user_id";
    private static final Preferences PREFS = Preferences.userNodeForPackage(UserSessionStore.class);

    private static UserRepository repository = new InMemoryUserRepository();
    private static UserProfile currentUser = resolveInitialUser();

    private UserSessionStore() {}

    public static void setRepository(UserRepository newRepository) {
        repository = newRepository;
        currentUser = resolveInitialUser();
    }

    private static UserProfile resolveInitialUser() {
        ObservableList<UserProfile> all = repository.findAll();
        if (all.isEmpty()) {
            return null;
        }
        long savedId = PREFS.getLong(KEY_ACTIVE_USER_ID, all.get(0).id());
        UserProfile found = repository.findById(savedId);
        return found != null ? found : all.get(0);
    }

    public static ObservableList<UserProfile> getUsers() {
        return repository.findAll();
    }

    public static UserProfile getCurrentUser() {
        return currentUser;
    }

    public static long getCurrentUserId() {
        return currentUser != null ? currentUser.id() : 1L;
    }

    public static void switchUser(UserProfile user) {
        if (user == null) {
            return;
        }
        currentUser = user;
        PREFS.putLong(KEY_ACTIVE_USER_ID, user.id());
    }

    public static UserProfile createAndSwitch(String name, String role) {
        UserProfile created = repository.create(name, role);
        switchUser(created);
        return created;
    }
}
