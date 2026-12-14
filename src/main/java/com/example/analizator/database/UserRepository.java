package com.example.analizator.database;

import com.example.analizator.model.UserProfile;
import javafx.collections.ObservableList;

public interface UserRepository {

    ObservableList<UserProfile> findAll();

    UserProfile findById(long id);

    UserProfile create(String name, String role);
}
