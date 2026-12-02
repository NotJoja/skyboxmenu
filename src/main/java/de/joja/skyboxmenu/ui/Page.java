package de.joja.skyboxmenu.ui;

import java.util.List;
import java.util.function.Supplier;

/** A tab of the menu: its form fields and how they turn into a command (without the "customskyboxes " prefix). */
public record Page(String title, List<Field> fields, Supplier<String> command) {}
