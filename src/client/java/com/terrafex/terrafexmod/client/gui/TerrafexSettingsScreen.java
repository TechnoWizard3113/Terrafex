package com.terrafex.terrafexmod.client.gui;

import com.terrafex.terrafexmod.client.TerrafexSettingsStore;
import com.terrafex.terrafexmod.config.TerrafexWorldSettings;
import com.terrafex.terrafexmod.config.TerrafexWorldSettings.BiomeCategory;
import com.terrafex.terrafexmod.config.TerrafexWorldSettings.ContinentSettings;
import com.terrafex.terrafexmod.config.TerrafexWorldSettings.ContinentalLayout;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;

public final class TerrafexSettingsScreen extends Screen {

    private static final int FOOTER_BUTTON_WIDTH = 90;
    private static final int FOOTER_BUTTON_HEIGHT = 20;

    private static final int TAB_Y = 43;
    private static final int CONTENT_TOP = 99;
    private static final int FOOTER_MARGIN = 60;

    private final Screen parent;

    private final Tab tab;

    private TerrafexWorldSettings draft;

    private int selectedContinent;

    private final List<IntSlider> biomeSliders =
            new ArrayList<>();

    private final List<IntSlider> continentBiomeSliders =
            new ArrayList<>();

    private IntSlider continentSizeSlider;
    private IntSlider continentMountainSlider;

    private enum Tab {
        WORLD,
        TERRAIN,
        BIOMES,
        CONTINENTS
    }

    public TerrafexSettingsScreen(Screen parent) {
        this(
                parent,
                TerrafexSettingsStore.get(),
                Tab.WORLD,
                0
        );
    }

    private TerrafexSettingsScreen(
            Screen parent,
            TerrafexWorldSettings settings,
            Tab tab,
            int selectedContinent
    ) {
        super(Component.literal("Terrafex World Settings"));

        if (parent == null) {
            throw new IllegalArgumentException(
                    "Parent screen cannot be null."
            );
        }

        if (settings == null || tab == null) {
            throw new IllegalArgumentException(
                    "Settings and tab cannot be null."
            );
        }

        this.parent = parent;
        this.draft = settings;
        this.tab = tab;

        this.selectedContinent = Math.max(
                0,
                Math.min(
                        selectedContinent,
                        settings.continentCount() - 1
                )
        );
    }

    @Override
    protected void init() {
        biomeSliders.clear();
        continentBiomeSliders.clear();

        continentSizeSlider = null;
        continentMountainSlider = null;

        createTabs();

        switch (tab) {
            case WORLD -> createWorldControls();
            case TERRAIN -> createTerrainControls();
            case BIOMES -> createBiomeControls();
            case CONTINENTS -> createContinentControls();
        }

        createFooter();
    }

    // ------------------------------------------------------------
    // Tabs
    // ------------------------------------------------------------

    private void createTabs() {
        Tab[] tabs = Tab.values();

        int spacing = 6;

        int availableWidth = Math.max(
                100,
                width - 30 - spacing * (tabs.length - 1)
        );

        int tabWidth = Math.min(
                110,
                availableWidth / tabs.length
        );

        int totalWidth =
                tabs.length * tabWidth
                        + (tabs.length - 1) * spacing;

        int startX = (width - totalWidth) / 2;

        for (int i = 0; i < tabs.length; i++) {
            Tab target = tabs[i];

            String label = switch (target) {
                case WORLD -> "World";
                case TERRAIN -> "Terrain";
                case BIOMES -> "Biomes";
                case CONTINENTS -> "Continents";
            };

            if (target == tab) {
                label = "[" + label + "]";
            }

            addRenderableWidget(
                    Button.builder(
                            Component.literal(label),
                            button -> openTab(target)
                    ).bounds(
                            startX + i * (tabWidth + spacing),
                            TAB_Y,
                            tabWidth,
                            22
                    ).build()
            );
        }
    }

    // ------------------------------------------------------------
    // World settings
    // ------------------------------------------------------------

    private void createWorldControls() {
        addGridSlider(
                "Ocean coverage",
                20,
                80,
                draft.oceanCoveragePercent(),
                0,
                6,
                CONTENT_TOP,
                value -> draft =
                        draft.withOceanCoveragePercent(value),
                value -> value + "%"
        );

        addGridSlider(
                "Number of continents",
                1,
                12,
                draft.continentCount(),
                1,
                6,
                CONTENT_TOP,
                value -> draft =
                        draft.withContinentCount(value),
                String::valueOf
        );

        addGridSlider(
                "Ocean separation",
                1_000,
                30_000,
                draft.oceanSeparationBlocks(),
                2,
                6,
                CONTENT_TOP,
                value -> draft =
                        draft.withOceanSeparationBlocks(value),
                value -> String.format("%,d blocks", value)
        );

        addGridSlider(
                "Overall continent size",
                40,
                200,
                draft.continentSizePercent(),
                3,
                6,
                CONTENT_TOP,
                value -> draft =
                        draft.withContinentSizePercent(value),
                value -> value + "%"
        );

        addGridSlider(
                "Generated region radius",
                10_000,
                100_000,
                draft.generatedRegionRadiusBlocks(),
                4,
                6,
                CONTENT_TOP,
                value -> draft =
                        draft.withGeneratedRegionRadiusBlocks(value),
                value -> String.format("%,d blocks", value)
        );

        GridBounds layoutBounds = gridBounds(
                5,
                6,
                CONTENT_TOP
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal(
                                "Layout: "
                                        + draft.continentalLayout().displayName()
                        ),
                        button -> cycleContinentalLayout()
                ).bounds(
                        layoutBounds.x(),
                        layoutBounds.y(),
                        layoutBounds.width(),
                        20
                ).build()
        );
    }

    // ------------------------------------------------------------
    // Terrain settings
    // ------------------------------------------------------------

    private void createTerrainControls() {
        addGridSlider(
                "Island frequency",
                0,
                50,
                draft.islandFrequencyPercent(),
                0,
                7,
                CONTENT_TOP,
                value -> draft =
                        draft.withIslandFrequencyPercent(value),
                value -> value + "%"
        );

        addGridSlider(
                "Mountain coverage",
                0,
                60,
                draft.mountainCoveragePercent(),
                1,
                7,
                CONTENT_TOP,
                value -> draft =
                        draft.withMountainCoveragePercent(value),
                value -> value + "%"
        );

        addGridSlider(
                "Mountain relief",
                50,
                200,
                draft.mountainReliefPercent(),
                2,
                7,
                CONTENT_TOP,
                value -> draft =
                        draft.withMountainReliefPercent(value),
                value -> value + "%"
        );

        addGridSlider(
                "Mountain snow line",
                100,
                240,
                draft.snowLineHeightBlocks(),
                3,
                7,
                CONTENT_TOP,
                value -> draft =
                        draft.withSnowLineHeightBlocks(value),
                value -> value + " blocks"
        );

        addGridSlider(
                "Coastline ruggedness",
                0,
                100,
                draft.coastlineRuggednessPercent(),
                4,
                7,
                CONTENT_TOP,
                value -> draft =
                        draft.withCoastlineRuggednessPercent(value),
                value -> value + "%"
        );

        addGridSlider(
                "River density",
                0,
                200,
                draft.riverDensityPercent(),
                5,
                7,
                CONTENT_TOP,
                value -> draft =
                        draft.withRiverDensityPercent(value),
                value -> value + "%"
        );

        addGridSlider(
                "Lake frequency",
                0,
                200,
                draft.lakeFrequencyPercent(),
                6,
                7,
                CONTENT_TOP,
                value -> draft =
                        draft.withLakeFrequencyPercent(value),
                value -> value + "%"
        );
    }

    // ------------------------------------------------------------
    // Biome settings
    // ------------------------------------------------------------

    private void createBiomeControls() {
        biomeSliders.clear();

        addBiomeSlider(
                BiomeCategory.FOREST,
                "Forest",
                0
        );

        addBiomeSlider(
                BiomeCategory.DESERT,
                "Desert",
                1
        );

        addBiomeSlider(
                BiomeCategory.GRASSLAND,
                "Grassland",
                2
        );

        addBiomeSlider(
                BiomeCategory.TUNDRA,
                "Tundra",
                3
        );

        addStatus(
                "Land biome total: " + biomeTotal() + "%"
        );
    }

    private void addBiomeSlider(
            BiomeCategory category,
            String label,
            int index
    ) {
        int currentValue = globalBiomePercent(category);

        IntSlider slider = addGridSlider(
                label,
                0,
                100,
                currentValue,
                index,
                4,
                CONTENT_TOP,
                value -> {
                    draft = draft.withBiomePercent(
                            category,
                            value
                    );

                    refreshGlobalBiomeSliders();
                },
                value -> value + "%"
        );

        biomeSliders.add(slider);
    }

    private void refreshGlobalBiomeSliders() {
        for (int i = 0; i < biomeSliders.size(); i++) {
            BiomeCategory category = BiomeCategory.values()[i];

            biomeSliders.get(i).syncValue(
                    globalBiomePercent(category)
            );
        }
    }

    private int globalBiomePercent(BiomeCategory category) {
        return switch (category) {
            case FOREST -> draft.forestPercent();
            case DESERT -> draft.desertPercent();
            case GRASSLAND -> draft.grasslandPercent();
            case TUNDRA -> draft.tundraPercent();
        };
    }

    private int biomeTotal() {
        return draft.forestPercent()
                + draft.desertPercent()
                + draft.grasslandPercent()
                + draft.tundraPercent();
    }

    // ------------------------------------------------------------
    // Individual continent settings
    // ------------------------------------------------------------

    private void createContinentControls() {
        ContinentSettings profile =
                draft.continents().get(selectedContinent);

        int center = width / 2;

        addRenderableWidget(
                Button.builder(
                        Component.literal("Previous"),
                        button -> selectContinent(
                                selectedContinent - 1
                        )
                ).bounds(
                        center - 145,
                        80,
                        85,
                        20
                ).build()
        );

        Button selectedLabel = Button.builder(
                Component.literal(
                        "Continent "
                                + (selectedContinent + 1)
                                + " / "
                                + draft.continentCount()
                ),
                button -> {
                }
        ).bounds(
                center - 50,
                80,
                100,
                20
        ).build();

        selectedLabel.active = false;
        addRenderableWidget(selectedLabel);

        addRenderableWidget(
                Button.builder(
                        Component.literal("Next"),
                        button -> selectContinent(
                                selectedContinent + 1
                        )
                ).bounds(
                        center + 60,
                        80,
                        85,
                        20
                ).build()
        );

        int top = CONTENT_TOP + 20;

        continentSizeSlider = addGridSlider(
                "Continent size",
                25,
                200,
                profile.sizePercent(),
                0,
                6,
                top,
                value -> updateSelectedContinent(
                        current -> current.withSizePercent(value)
                ),
                value -> value + "%"
        );

        continentMountainSlider = addGridSlider(
                "Mountain coverage",
                0,
                60,
                profile.mountainCoveragePercent(),
                1,
                6,
                top,
                value -> updateSelectedContinent(
                        current ->
                                current.withMountainCoveragePercent(value)
                ),
                value -> value + "%"
        );

        addContinentBiomeSlider(
                BiomeCategory.FOREST,
                "Forest",
                2,
                top
        );

        addContinentBiomeSlider(
                BiomeCategory.DESERT,
                "Desert",
                3,
                top
        );

        addContinentBiomeSlider(
                BiomeCategory.GRASSLAND,
                "Grassland",
                4,
                top
        );

        addContinentBiomeSlider(
                BiomeCategory.TUNDRA,
                "Tundra",
                5,
                top
        );

        addStatus(
                "Continent land biome total: "
                        + continentBiomeTotal() + "%"
        );
    }

    private void addContinentBiomeSlider(
            BiomeCategory category,
            String label,
            int index,
            int top
    ) {
        ContinentSettings profile =
                draft.continents().get(selectedContinent);

        IntSlider slider = addGridSlider(
                label,
                0,
                100,
                continentBiomePercent(profile, category),
                index,
                6,
                top,
                value -> updateSelectedContinent(
                        current -> current.withBiomePercent(
                                category,
                                value
                        )
                ),
                value -> value + "%"
        );

        continentBiomeSliders.add(slider);
    }

    private void updateSelectedContinent(
            UnaryOperator<ContinentSettings> update
    ) {
        ContinentSettings current =
                draft.continents().get(selectedContinent);

        ContinentSettings updated = update.apply(current);

        draft = draft.withContinentSettings(
                selectedContinent,
                updated
        );

        refreshContinentSliders();
    }

    private void refreshContinentSliders() {
        ContinentSettings profile =
                draft.continents().get(selectedContinent);

        if (continentSizeSlider != null) {
            continentSizeSlider.syncValue(profile.sizePercent());
        }

        if (continentMountainSlider != null) {
            continentMountainSlider.syncValue(
                    profile.mountainCoveragePercent()
            );
        }

        for (int i = 0; i < continentBiomeSliders.size(); i++) {
            BiomeCategory category = BiomeCategory.values()[i];

            continentBiomeSliders.get(i).syncValue(
                    continentBiomePercent(profile, category)
            );
        }
    }

    private int continentBiomePercent(
            ContinentSettings profile,
            BiomeCategory category
    ) {
        return switch (category) {
            case FOREST -> profile.forestPercent();
            case DESERT -> profile.desertPercent();
            case GRASSLAND -> profile.grasslandPercent();
            case TUNDRA -> profile.tundraPercent();
        };
    }

    private int continentBiomeTotal() {
        ContinentSettings profile =
                draft.continents().get(selectedContinent);

        return profile.forestPercent()
                + profile.desertPercent()
                + profile.grasslandPercent()
                + profile.tundraPercent();
    }

    private void selectContinent(int index) {
        if (index < 0 || index >= draft.continentCount()) {
            return;
        }

        minecraft.setScreenAndShow(
                new TerrafexSettingsScreen(
                        parent,
                        draft,
                        Tab.CONTINENTS,
                        index
                )
        );
    }

    // ------------------------------------------------------------
    // Grid positioning and slider creation
    // ------------------------------------------------------------

    private IntSlider addGridSlider(
            String label,
            int minimum,
            int maximum,
            int initialValue,
            int index,
            int total,
            int top,
            IntConsumer onChange,
            IntFunction<String> formatter
    ) {
        GridBounds bounds = gridBounds(
                index,
                total,
                top
        );

        IntSlider slider = new IntSlider(
                bounds.x(),
                bounds.y(),
                bounds.width(),
                20,
                label,
                minimum,
                maximum,
                initialValue,
                formatter,
                onChange
        );

        addRenderableWidget(slider);

        return slider;
    }

    private GridBounds gridBounds(
            int index,
            int total,
            int top
    ) {
        int columns;

        if (width >= 600 || total >= 6) {
            columns = 2;
        } else {
            columns = 1;
        }

        int gap = 16;

        int sliderWidth;

        if (columns == 2) {
            sliderWidth = Math.max(
                    110,
                    Math.min(
                            360,
                            (width - 48 - gap) / 2
                    )
            );
        } else {
            sliderWidth = Math.max(
                    110,
                    Math.min(
                            560,
                            width - 40
                    )
            );
        }

        int totalWidth =
                columns * sliderWidth
                        + (columns - 1) * gap;

        int startX = (width - totalWidth) / 2;

        int rows = (total + columns - 1) / columns;

        int row = index / columns;
        int column = index % columns;

        int footerTop = height - FOOTER_MARGIN;

        int lastAllowedY = footerTop - 20;

        int rowSpacing;

        if (rows <= 1) {
            rowSpacing = 52;
        } else {
            int availableSpacing =
                    (lastAllowedY - top) / (rows - 1);

            rowSpacing = Math.max(
                    20,
                    Math.min(54, availableSpacing)
            );
        }

        int x = startX + column * (sliderWidth + gap);
        int y = top + row * rowSpacing;

        return new GridBounds(
                x,
                y,
                sliderWidth
        );
    }

    private record GridBounds(
            int x,
            int y,
            int width
    ) {
    }

    private void addStatus(String text) {
        Button status = Button.builder(
                Component.literal(text),
                button -> {
                }
        ).bounds(
                width / 2 - 145,
                height - 57,
                290,
                18
        ).build();

        status.active = false;

        addRenderableWidget(status);
    }

    // ------------------------------------------------------------
    // Continental layout
    // ------------------------------------------------------------

    private void cycleContinentalLayout() {
        ContinentalLayout[] layouts =
                ContinentalLayout.values();

        int next = (
                draft.continentalLayout().ordinal() + 1
        ) % layouts.length;

        draft = draft.withContinentalLayout(layouts[next]);

        minecraft.setScreenAndShow(
                new TerrafexSettingsScreen(
                        parent,
                        draft,
                        Tab.WORLD,
                        selectedContinent
                )
        );
    }

    // ------------------------------------------------------------
    // Tab and footer actions
    // ------------------------------------------------------------

    private void openTab(Tab target) {
        minecraft.setScreenAndShow(
                new TerrafexSettingsScreen(
                        parent,
                        draft,
                        target,
                        selectedContinent
                )
        );
    }

    private void createFooter() {
        int spacing = 8;

        int totalWidth =
                FOOTER_BUTTON_WIDTH * 3
                        + spacing * 2;

        int startX = (width - totalWidth) / 2;
        int y = height - 30;

        addRenderableWidget(
                Button.builder(
                        Component.literal("Done"),
                        button -> saveAndReturn()
                ).bounds(
                        startX,
                        y,
                        FOOTER_BUTTON_WIDTH,
                        FOOTER_BUTTON_HEIGHT
                ).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("Reset"),
                        button -> minecraft.setScreenAndShow(
                                new TerrafexSettingsScreen(
                                        parent,
                                        TerrafexWorldSettings.defaults(),
                                        tab,
                                        selectedContinent
                                )
                        )
                ).bounds(
                        startX + FOOTER_BUTTON_WIDTH + spacing,
                        y,
                        FOOTER_BUTTON_WIDTH,
                        FOOTER_BUTTON_HEIGHT
                ).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("Cancel"),
                        button -> onClose()
                ).bounds(
                        startX + (FOOTER_BUTTON_WIDTH + spacing) * 2,
                        y,
                        FOOTER_BUTTON_WIDTH,
                        FOOTER_BUTTON_HEIGHT
                ).build()
        );
    }

    private void saveAndReturn() {
        TerrafexSettingsStore.set(draft);
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }

    // ------------------------------------------------------------
    // Integer slider
    // ------------------------------------------------------------

    private static final class IntSlider
            extends AbstractSliderButton {

        private final String label;
        private final int minimum;
        private final int maximum;

        private final IntFunction<String> formatter;
        private final IntConsumer onChange;

        private IntSlider(
                int x,
                int y,
                int width,
                int height,
                String label,
                int minimum,
                int maximum,
                int initialValue,
                IntFunction<String> formatter,
                IntConsumer onChange
        ) {
            super(
                    x,
                    y,
                    width,
                    height,
                    Component.empty(),
                    normalize(
                            initialValue,
                            minimum,
                            maximum
                    )
            );

            if (minimum >= maximum) {
                throw new IllegalArgumentException(
                        "Slider minimum must be less than maximum."
                );
            }

            this.label = label;
            this.minimum = minimum;
            this.maximum = maximum;
            this.formatter = formatter;
            this.onChange = onChange;

            updateMessage();
        }

        @Override
        protected void updateMessage() {
            if (formatter == null) {
                setMessage(Component.empty());
                return;
            }

            setMessage(
                    Component.literal(
                            label + ": "
                                    + formatter.apply(currentValue())
                    )
            );
        }

        @Override
        protected void applyValue() {
            if (onChange != null) {
                onChange.accept(currentValue());
            }

            updateMessage();
        }

        private int currentValue() {
            return minimum + (int) Math.round(
                    value * (maximum - minimum)
            );
        }

        private void syncValue(int newValue) {
            this.value = normalize(
                    newValue,
                    minimum,
                    maximum
            );

            updateMessage();
        }

        private static double normalize(
                int value,
                int minimum,
                int maximum
        ) {
            if (minimum >= maximum) {
                return 0.0;
            }

            return Math.max(
                    0.0,
                    Math.min(
                            1.0,
                            (value - minimum)
                                    / (double) (maximum - minimum)
                    )
            );
        }
    }
}
