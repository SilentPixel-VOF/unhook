package org.example.clean;

/** An app with no Google code at all: it must produce no finding. */
public final class Main {
    // Mentions Google only in a string, which is not a class and must not match.
    public static final String NOTE = "com.google.firebase.analytics.FirebaseAnalytics";
}
