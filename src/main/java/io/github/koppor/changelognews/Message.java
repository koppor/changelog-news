package io.github.koppor.changelognews;

import java.text.MessageFormat;
import java.util.ResourceBundle;

/// The texts in `messages.properties`, one constant per key: a mistyped key does not compile.
enum Message {
    CANCELLED,
    UNAVAILABLE,
    FIRST_RUN,
    NOTHING_NEW,
    SHOWING,
    CANNOT_REMEMBER,
    CANNOT_LOAD_ICON,
    TITLE,
    CHANGES_BY,
    CHANGES_BY_ME,
    CANCEL,
    CONTINUE;

    static final ResourceBundle BUNDLE = ResourceBundle.getBundle("io.github.koppor.changelognews.messages");

    /// The text, filled with `arguments`.
    String format(Object... arguments) {
        return MessageFormat.format(BUNDLE.getString(name()), arguments);
    }
}
