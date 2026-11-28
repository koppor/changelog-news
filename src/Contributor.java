package io.github.koppor.changelognews;

/// Who wrote a changelog entry, seen from the person running the tool: somebody else by name, or me.
///
/// A sealed type instead of a name with a reserved value: a `switch` over it is checked for completeness by
/// the compiler, and no real contributor can collide with a marker string.
sealed interface Contributor {

    /// Somebody else, by the name recorded in git.
    record Other(String name) implements Contributor {
    }

    /// The person running the tool: an entry committed under the checkout's `user.email`.
    record Me() implements Contributor {
    }
}
