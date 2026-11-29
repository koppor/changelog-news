package io.github.koppor.changelognews;

import java.util.List;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextFlow;

/// The news as a scrollable page: a title per contributor group, the release section and the heading of each
/// entry, then the entry itself with links opening through `openUrl`.
///
/// Styled through the `title-3`, `title-4` and `text-muted` classes of the AtlantaFX theme.
final class NewsView extends ScrollPane {

    private static final Insets PAGE_PADDING = new Insets(16);
    private static final Insets ENTRY_PADDING = new Insets(0, 0, 4, 16);
    private static final double GROUP_GAP = 12;
    private static final double SECTION_GAP = 10;
    private static final double HEADING_GAP = 4;

    private final VBox page = new VBox(6);
    private final Consumer<String> openUrl;

    NewsView(News news, Consumer<String> openUrl) {
        this.openUrl = openUrl;
        page.setPadding(PAGE_PADDING);
        news.grouped().forEach(this::addGroup);
        setContent(page);
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        // No frame around the page: the window is the frame.
        getStyleClass().add("edge-to-edge");
    }

    private void addGroup(Contributor contributor, List<AttributedEntry> entries) {
        addTitle(News.groupTitle(contributor), GROUP_GAP, "title-3");
        String section = "";
        String heading = "";
        for (AttributedEntry item : entries) {
            if (!item.entry().section().equals(section)) {
                section = item.entry().section();
                heading = "";
                addTitle(section, SECTION_GAP, "title-4");
            }
            if (!item.entry().heading().equals(heading)) {
                heading = item.entry().heading();
                addTitle(heading, HEADING_GAP, "text-muted");
            }
            TextFlow entry = InlineMarkdown.render(item.entry().text(), openUrl);
            entry.setPadding(ENTRY_PADDING);
            page.getChildren().add(entry);
        }
    }

    private void addTitle(String text, double gapAbove, String... styleClasses) {
        Label title = new Label(text);
        title.getStyleClass().addAll(styleClasses);
        title.setPadding(new Insets(gapAbove, 0, 0, 0));
        page.getChildren().add(title);
    }
}
