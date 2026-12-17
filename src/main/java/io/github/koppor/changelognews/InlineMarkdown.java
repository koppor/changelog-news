package io.github.koppor.changelognews;

import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/// Renders the inline markup a changelog entry uses — `**bold**`, `*italic*`, `` `code` ``, `<kbd>key</kbd>`,
/// `[label](url)`, `<url>` and bare URLs — into a [TextFlow], styled through the `bold`, `italic` and
/// `font-monospace` classes of `news.css`.
final class InlineMarkdown {

    /// No space inside the asterisks, so that `2 * 3 * 4` stays as it is.
    static final String ITALIC = "\\*(?=\\S)(?<italic>[^*]+)(?<=\\S)\\*";

    private static final String BOLD = "\\*\\*(?<bold>.+?)\\*\\*";
    private static final String CODE = "`(?<code>[^`]+)`";
    private static final String KEY = "<kbd>(?<key>[^<]+)</kbd>";
    private static final String LINK = "\\[(?<label>[^\\]]+)]\\((?<url>https?://[^)]+)\\)";
    private static final String AUTOLINK = "<(?<auto>https?://[^>\\s]+)>";
    /// A bare URL ends before whitespace, a closing bracket and the punctuation a sentence may follow it with.
    private static final String BARE_URL = "(?<bare>https?://[^\\s<>)\\]]*[^\\s<>)\\].,;:!?])";
    private static final Pattern MARKUP = Pattern.compile(String.join("|", BOLD, ITALIC, CODE, KEY, LINK, AUTOLINK, BARE_URL));

    private static final String BOLD_CLASS = "bold";
    private static final String ITALIC_CLASS = "italic";
    private static final String CODE_CLASS = "font-monospace";

    private InlineMarkdown() {
    }

    /// `line` as a flow of text and links, the links opening through `openUrl`.
    static TextFlow render(String line, Consumer<String> openUrl) {
        TextFlow flow = new TextFlow();
        Matcher matcher = MARKUP.matcher(line);
        int plainFrom = 0;
        while (matcher.find()) {
            flow.getChildren().add(new Text(line.substring(plainFrom, matcher.start())));
            flow.getChildren().addAll(markup(matcher, openUrl));
            plainFrom = matcher.end();
        }
        flow.getChildren().add(new Text(line.substring(plainFrom)));
        return flow;
    }

    /// The nodes for one match of [#MARKUP]: bold and italic text may nest code and links, so they are rendered again.
    private static List<Node> markup(Matcher matcher, Consumer<String> openUrl) {
        if (matcher.group("bold") != null) {
            return styled(matcher.group("bold"), BOLD_CLASS, openUrl);
        }
        if (matcher.group("italic") != null) {
            return styled(matcher.group("italic"), ITALIC_CLASS, openUrl);
        }
        if (matcher.group("code") != null || matcher.group("key") != null) {
            Text code = new Text(matcher.group("code") != null ? matcher.group("code") : matcher.group("key"));
            code.getStyleClass().add(CODE_CLASS);
            return List.of(code);
        }
        if (matcher.group("label") != null) {
            return List.of(link(matcher.group("label"), matcher.group("url"), openUrl));
        }
        String url = matcher.group("auto") != null ? matcher.group("auto") : matcher.group("bare");
        return List.of(link(url, url, openUrl));
    }

    private static List<Node> styled(String content, String styleClass, Consumer<String> openUrl) {
        List<Node> nodes = List.copyOf(render(content, openUrl).getChildren());
        nodes.forEach(node -> node.getStyleClass().add(styleClass));
        return nodes;
    }

    private static Hyperlink link(String label, String url, Consumer<String> openUrl) {
        Hyperlink hyperlink = new Hyperlink(label);
        hyperlink.setPadding(Insets.EMPTY);
        hyperlink.setOnAction(_ -> openUrl.accept(url));
        return hyperlink;
    }
}
