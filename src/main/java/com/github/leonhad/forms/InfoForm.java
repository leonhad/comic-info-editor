package com.github.leonhad.forms;

import com.github.leonhad.components.RatingComponent;
import com.github.leonhad.document.Metadata;
import com.github.leonhad.integration.Link;
import com.github.leonhad.integration.Staff;
import com.github.leonhad.utils.CodeValue;
import com.github.leonhad.utils.ISOLanguage;

import javax.swing.*;
import javax.swing.undo.CannotUndoException;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.List;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class InfoForm extends JDialog {

    private static final List<String> WRITING_LIST = List.of(
            "Story", "Original Creator", "Concept",
            "Series Composition", "Script", "Storyboard", "Leica Reel"
    );

    public static final String UNKNOWN = "Unknown";

    private final transient Metadata metadata;

    private final JTextField titleField = new JTextField();

    private final JTextField series = new JTextField();

    private final JTextField number = new JTextField();

    private final JTextField count = new JTextField();

    private final JTextArea summary = new JTextArea();

    private final JTextField year = new JTextField();

    private final JTextField month = new JTextField();

    private final JTextField day = new JTextField();

    private final JTextField writer = new JTextField();

    private final JTextField penciller = new JTextField();

    private final JTextField inker = new JTextField();

    private final JTextField colorist = new JTextField();

    private final JTextField letterer = new JTextField();

    private final JTextField coverArtist = new JTextField();

    private final JTextField editor = new JTextField();

    private final JTextField translator = new JTextField();

    private final JTextField publisher = new JTextField();

    private final JTextField imprint = new JTextField();

    private final JTextField genre = new JTextField();

    private final JTextField tags = new JTextField();

    private final JTextField web = new JTextField();

    private final JComboBox<ISOLanguage> languageIso = new JComboBox<>();

    private final JTextField format = new JTextField();

    private final JComboBox<String> ageRating = new JComboBox<>();

    private final JComboBox<CodeValue> blackAndWhite = new JComboBox<>();

    private final JComboBox<CodeValue> manga = new JComboBox<>();

    private final JTextField characters = new JTextField();

    private final JTextField teams = new JTextField();

    private final JTextField locations = new JTextField();

    private final JTextField scanInformation = new JTextField();

    private final JTextField gtin = new JTextField();

    private final JTextField volume = new JTextField();

    private final RatingComponent communityRating = new RatingComponent();

    public InfoForm(Frame parent, Metadata metadata) {
        super(parent);
        setResizable(false);

        this.metadata = metadata;

        setTitle("Edit metadata");

        initFieldData();

        var panel = createFieldPanel();

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(createOptionsPanel(), BorderLayout.SOUTH);

        setMinimumSize(new Dimension(600, 1));

        loadMetadata();

        addKeyListener(panel.getComponents());

        setVisible(true);
        pack();

        setLocationRelativeTo(parent);
    }

    private void loadMetadata() {
        titleField.setText(metadata.getTitle());
        series.setText(metadata.getSeries());
        number.setText(metadata.getNumber());
        count.setText(metadata.getCount());
        summary.setText(metadata.getSummary());
        year.setText(metadata.getYear());
        month.setText(metadata.getMonth());
        day.setText(metadata.getDay());
        writer.setText(metadata.getWriter());
        penciller.setText(metadata.getPenciller());
        inker.setText(metadata.getInker());
        colorist.setText(metadata.getColorist());
        letterer.setText(metadata.getLetterer());
        coverArtist.setText(metadata.getCoverArtist());
        editor.setText(metadata.getEditor());
        translator.setText(metadata.getTranslator());
        publisher.setText(metadata.getPublisher());
        imprint.setText(metadata.getImprint());
        genre.setText(metadata.getGenre());
        tags.setText(metadata.getTags());
        web.setText(metadata.getWeb());
        format.setText(metadata.getFormat());
        gtin.setText(metadata.getGtin());
        volume.setText(metadata.getVolume());
        characters.setText(metadata.getCharacters());
        teams.setText(metadata.getTeams());
        locations.setText(metadata.getLocations());
        scanInformation.setText(metadata.getScanInformation());
        communityRating.setText(metadata.getCommunityRating());

        selectItem(languageIso, v -> v.getIsoCode().equals(metadata.getLanguageIso()));
        selectItem(ageRating, v -> v.equals(metadata.getAgeRating()));
        selectItem(blackAndWhite, v -> v.getCode().equals(metadata.getBlackAndWhite()));
        selectItem(manga, v -> v.getCode().equals(metadata.getManga()));
    }

    private <T> void selectItem(JComboBox<T> item, Predicate<T> equals) {
        for (int i = 0; i < item.getItemCount(); i++) {
            T t = item.getItemAt(i);
            if (equals.test(t)) {
                item.setSelectedIndex(i);
                break;
            }
        }
    }

    private void confirm() {
        metadata.setTitle(titleField.getText());
        metadata.setSeries(series.getText());
        metadata.setNumber(number.getText());
        metadata.setCount(count.getText());
        metadata.setSummary(summary.getText());
        metadata.setYear(year.getText());
        metadata.setMonth(month.getText());
        metadata.setDay(day.getText());
        metadata.setWriter(writer.getText());
        metadata.setPenciller(penciller.getText());
        metadata.setInker(inker.getText());
        metadata.setColorist(colorist.getText());
        metadata.setLetterer(letterer.getText());
        metadata.setCoverArtist(coverArtist.getText());
        metadata.setEditor(editor.getText());
        metadata.setTranslator(translator.getText());
        metadata.setPublisher(publisher.getText());
        metadata.setImprint(imprint.getText());
        metadata.setGenre(genre.getText());
        metadata.setTags(tags.getText());
        metadata.setWeb(web.getText());
        metadata.setFormat(format.getText());
        metadata.setCharacters(characters.getText());
        metadata.setTeams(teams.getText());
        metadata.setLocations(locations.getText());
        metadata.setScanInformation(scanInformation.getText());
        metadata.setCommunityRating(communityRating.getText());
        metadata.setGtin(gtin.getText());
        metadata.setVolume(volume.getText());

        metadata.setAgeRating((String) ageRating.getSelectedItem());
        metadata.setLanguageIso(Optional.ofNullable((ISOLanguage) languageIso.getSelectedItem()).map(ISOLanguage::getIsoCode).orElse(null));
        metadata.setBlackAndWhite(Optional.ofNullable((CodeValue) blackAndWhite.getSelectedItem()).map(CodeValue::getCode).orElse(null));
        metadata.setManga(Optional.ofNullable((CodeValue) manga.getSelectedItem()).map(CodeValue::getCode).orElse(null));

        dispose();
    }

    private JPanel createOptionsPanel() {
        var panel = new JPanel();
        panel.setLayout(new FlowLayout());

        var search = new JButton("Search");
        search.addActionListener(e -> search());
        search.setMnemonic('s');
        panel.add(search);

        var confirm = new JButton("Confirm");
        confirm.addActionListener(e -> confirm());
        confirm.setMnemonic('f');
        panel.add(confirm);

        var cancel = new JButton("Cancel");
        cancel.addActionListener(e -> this.dispose());
        cancel.setActionCommand("cancel");
        cancel.setMnemonic('c');
        panel.add(cancel);

        return panel;
    }

    private JPanel createFieldPanel() {
        summary.setLineWrap(true);
        summary.setRows(4);
        summary.setBorder(BorderFactory.createEtchedBorder());

        var layout = new GridBagLayout();
        layout.columnWeights = new double[]{0, 1, 0, 1};
        var panel = new JPanel(layout);
        var row = 0;
        addField(panel, row++, 0, "Title:", titleField, 3, true);
        addField(panel, row++, 0, "Series:", series, 3, true);
        addField(panel, row, 0, "Issue/Chapter number:", number, 1, true);
        addField(panel, row++, 2, "Book count:", count, 1, true);
        addField(panel, row++, 0, "Summary:", new JScrollPane(summary), 3, true, true);
        addField(panel, row++, 0, "Volume:", volume, 1, true);
        addField(panel, row, 0, "Year:", year, 1, true);
        addField(panel, row++, 2, "Month:", month, 1, true);
        addField(panel, row, 0, "Day:", day, 1, true);
        addField(panel, row++, 2, "Language:", languageIso, 1, true);
        addField(panel, row++, 0, "Writer:", writer, 3, true);
        addField(panel, row++, 0, "Penciller:", penciller, 3, true);
        addField(panel, row++, 0, "Inker:", inker, 3, true);
        addField(panel, row++, 0, "Colorist:", colorist, 3, true);
        addField(panel, row++, 0, "Letterer:", letterer, 3, true);
        addField(panel, row++, 0, "Cover artist:", coverArtist, 3, true);
        addField(panel, row++, 0, "Editor:", editor, 3, true);
        addField(panel, row++, 0, "Translator:", translator, 3, true);
        addField(panel, row++, 0, "Publisher:", publisher, 3, true);
        addField(panel, row++, 0, "Imprint:", imprint, 3, true);
        addField(panel, row++, 0, "Genre:", genre, 3, true);
        addField(panel, row++, 0, "Tags:", tags, 3, true);
        addField(panel, row++, 0, "Web:", web, 3, true);
        addField(panel, row++, 0, "Characters:", characters, 3, true);
        addField(panel, row++, 0, "Teams:", teams, 3, true);
        addField(panel, row++, 0, "Locations:", locations, 3, true);
        addField(panel, row++, 0, "Scan Information:", scanInformation, 3, true);
        addField(panel, row, 0, "Format:", format, 1, true);
        addField(panel, row++, 2, "Age rating:", ageRating, 1, true);
        addField(panel, row, 0, "Black & white:", blackAndWhite, 1, true);
        addField(panel, row++, 2, "Manga:", manga, 1, true);
        addField(panel, row, 0, "Community rating:", communityRating, 1, false);
        addField(panel, row, 2, "GTIN/ISBN:", gtin, 1, true);

        return panel;
    }

    private static void addField(JPanel panel, int row, int labelColumn, String label, Component field, int fieldSpan, boolean grow) {
        addGridBagComponent(panel, new JLabel(label), labelColumn, row, 1, 0, 0, GridBagConstraints.NONE);
        addGridBagComponent(panel, field, labelColumn + 1, row, fieldSpan, grow ? 1 : 0, 0,
                grow ? GridBagConstraints.BOTH : GridBagConstraints.NONE);
    }

    private static void addField(JPanel panel, int row, int labelColumn, String label, Component field, int fieldSpan, boolean grow, boolean growVertically) {
        addGridBagComponent(panel, new JLabel(label), labelColumn, row, 1, 0, 0, GridBagConstraints.NONE);
        addGridBagComponent(panel, field, labelColumn + 1, row, fieldSpan, grow ? 1 : 0, growVertically ? 1 : 0,
                growVertically ? GridBagConstraints.BOTH : grow ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE);
    }

    private static void addGridBagComponent(JPanel panel, Component component, int column, int row, int columnSpan,
                                            double weightX, double weightY, int fill) {
        var constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = columnSpan;
        constraints.weightx = weightX;
        constraints.weighty = weightY;
        constraints.fill = fill;
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.insets = new Insets(2, 4, 2, 4);
        panel.add(component, constraints);
    }

    private void initFieldData() {
        ageRating.addItem(UNKNOWN);
        ageRating.addItem("Rating Pending");
        ageRating.addItem("Early Childhood");
        ageRating.addItem("Everyone");
        ageRating.addItem("G");
        ageRating.addItem("Everyone 10+");
        ageRating.addItem("PG");
        ageRating.addItem("Kids to Adults");
        ageRating.addItem("Teen");
        ageRating.addItem("MA15+");
        ageRating.addItem("Mature 17+");
        ageRating.addItem("M");
        ageRating.addItem("R18+");
        ageRating.addItem("Adults Only 18+");
        ageRating.addItem("X18+");

        blackAndWhite.addItem(new CodeValue(UNKNOWN, UNKNOWN));
        blackAndWhite.addItem(new CodeValue("No", "No"));
        blackAndWhite.addItem(new CodeValue("Yes", "Yes"));

        manga.addItem(new CodeValue(UNKNOWN, UNKNOWN));
        manga.addItem(new CodeValue("No", "No"));
        manga.addItem(new CodeValue("Yes", "Yes"));
        manga.addItem(new CodeValue("YesAndRightToLeft", "Yes and right to left"));

        var items = ISOLanguage.list();
        items.forEach(languageIso::addItem);

        var locale = Locale.getDefault().toLanguageTag();
        languageIso.setSelectedItem(items.stream().filter(x -> x.getIsoCode().equals(locale)).findFirst().orElse(null));
    }

    private void addCtrlZAction(Component component, UndoManager undoManager) {
        component.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                try {
                    if (e.getKeyCode() == KeyEvent.VK_Z && e.getModifiersEx() == Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() && undoManager.canUndo()) {
                        undoManager.undo();
                    } else if (e.getKeyCode() == KeyEvent.VK_Y && e.getModifiersEx() == Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() && undoManager.canRedo()) {
                        undoManager.redo();
                    }
                } catch (CannotUndoException ex) {
                    Logger.getLogger(InfoForm.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    private void addKeyListener(Component[] components) {
        for (var component : components) {
            if (component instanceof JTextField) {
                var undoManager = new UndoManager();
                ((JTextField) component).getDocument().addUndoableEditListener(undoManager);
                addCtrlZAction(component, undoManager);
            } else if (component instanceof JTextArea) {
                var undoManager = new UndoManager();
                ((JTextArea) component).getDocument().addUndoableEditListener(undoManager);
                addCtrlZAction(component, undoManager);
            }

            component.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        dispose();
                    }
                }
            });

            if (component instanceof Container) {
                addKeyListener(((Container) component).getComponents());
            }
        }
    }

    private void search() {
        var searchForm = new SearchForm((Frame) getParent());
        var m = searchForm.getSelectedItem();
        if (m != null) {
            this.titleField.setText(m.getTitle());
            this.summary.setText(Optional.ofNullable(m.getDescription())
                    .map(d -> d.replaceAll("<br\\s*/?>", "\n"))
                    .map(d -> d.replaceAll("<[^>]*>", ""))
                    .orElse(""));
            this.volume.setText(Optional.ofNullable(m.getVolumes())
                    .map(Objects::toString)
                    .orElseGet(() -> Optional.ofNullable(m.getChapters()).map(Objects::toString).orElse("")));
            this.genre.setText(String.join(", ", Optional.ofNullable(m.getGenres()).orElseGet(List::of)));
            this.tags.setText(String.join(", ", Optional.ofNullable(m.getTags()).orElseGet(List::of)));
            this.format.setText(m.getFormat());

            if ("MANGA".equalsIgnoreCase(m.getFormat())) {
                this.manga.setSelectedIndex(2);
            } else {
                this.manga.setSelectedIndex(1);
            }
            var staff = Optional.ofNullable(m.getStaff()).orElseGet(List::of);

            this.writer.setText(staff.stream()
                    .filter(s -> WRITING_LIST.stream().anyMatch(l -> s.getRole().contains(l)))
                    .map(Staff::getName)
                    .collect(Collectors.joining(", ")));

            this.colorist.setText(staff.stream()
                    .filter(s -> s.getRole().contains("Color"))
                    .map(Staff::getName)
                    .collect(Collectors.joining(", ")));

            this.editor.setText(staff.stream()
                    .filter(s -> s.getRole().contains("Editor"))
                    .map(Staff::getName)
                    .collect(Collectors.joining(", ")));

            this.letterer.setText(staff.stream()
                    .filter(s -> s.getRole().contains("Lettering"))
                    .map(Staff::getName)
                    .collect(Collectors.joining(", ")));

            this.translator.setText(staff.stream()
                    .filter(s -> s.getRole().contains("Translator"))
                    .map(Staff::getName)
                    .collect(Collectors.joining(", ")));

            this.day.setText(Optional.ofNullable(m.getStartDay()).map(Objects::toString).orElse(""));
            this.month.setText(Optional.ofNullable(m.getStartMonth()).map(Objects::toString).orElse(""));
            this.year.setText(Optional.ofNullable(m.getStartYear()).map(Objects::toString).orElse(""));

            this.characters.setText(String.join(", ", Optional.ofNullable(m.getCharacters()).orElseGet(List::of)));


            if (m.getAverageScore() != null) {
                // Original: [0.0, 100.0]. Convert to [0, 5].
                this.communityRating.setText(String.valueOf((int) (m.getAverageScore() / 20)));
            }

            var links = new ArrayList<String>();
            Optional.ofNullable(m.getSiteUrl()).map(Objects::toString).ifPresent(links::add);
            Optional.ofNullable(m.getExternalLinks()).orElseGet(List::of).stream()
                    .map(Link::getUrl)
                    .map(Objects::toString)
                    .map(Objects::toString)
                    .forEach(links::add);

            this.web.setText(links.stream().distinct().collect(Collectors.joining(",")));
        }
    }
}
