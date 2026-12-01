package dev.jpcode.eccore.util;

import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/**
 * NeoForge port: a small stand-in for Placeholder API's "Simplified Text Format" (Fabric only).
 *
 * <p>Supported tags: color names ({@code <red>}), {@code <color:#ff8800>} / {@code <c:gold>} / {@code <#ff8800>},
 * {@code <bold>/<b>}, {@code <italic>/<i>/<em>}, {@code <underline>/<u>}, {@code <strikethrough>/<st>},
 * {@code <obfuscated>/<obf>}, {@code <gradient:c1:c2:...>/<gr>}, {@code <rainbow>/<rb>}, {@code <reset>/<r>},
 * {@code <br>}, and (not in safe mode) {@code <url:'https://...'>} and {@code <hover:'text'>}.
 * Closing: {@code </tag>} or {@code </>}. Escape a literal bracket with {@code \<}.</p>
 */
public final class SimpleTagParser {
    private SimpleTagParser() {}

    private record Segment(String text, Style style) {}

    private record Frame(String name, Style style, int segmentStart, List<TextColor> gradient, boolean rainbow) {}

    public static Component parse(String input) {
        return parse(input, Style.EMPTY, false);
    }

    public static Component parseSafe(String input) {
        return parse(input, Style.EMPTY, true);
    }

    /** Parses tags inside every literal piece of an existing component (keeps the pieces' own styles). */
    public static Component parseComponent(Component component, boolean safe) {
        MutableComponent out = Component.empty();
        component.visit((style, text) -> {
            out.append(parse(text, style, safe));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    public static Component parse(String input, Style baseStyle, boolean safe) {
        List<Segment> segments = new ArrayList<>();
        Deque<Frame> stack = new ArrayDeque<>();
        Style current = baseStyle;
        StringBuilder text = new StringBuilder();

        int i = 0;
        int n = input.length();
        while (i < n) {
            char ch = input.charAt(i);
            if (ch == '\\' && i + 1 < n && input.charAt(i + 1) == '<') {
                text.append('<');
                i += 2;
                continue;
            }
            if (ch == '<') {
                int end = findTagEnd(input, i + 1);
                if (end > 0) {
                    String raw = input.substring(i + 1, end);
                    boolean closing = raw.startsWith("/");
                    String body = closing ? raw.substring(1).trim() : raw.trim();
                    String[] parts = splitArgs(body);
                    String name = parts.length == 0 ? "" : parts[0].toLowerCase(Locale.ROOT);

                    if (closing) {
                        if (!stack.isEmpty()) {
                            flush(text, current, segments);
                            Frame frame = popMatching(stack, name);
                            if (frame != null) {
                                applyColorEffect(frame, segments);
                                current = frame.style();
                            }
                            i = end + 1;
                            continue;
                        }
                    } else {
                        TagResult result = openTag(name, parts, current, safe);
                        if (result != null) {
                            flush(text, current, segments);
                            if (result.newline) {
                                segments.add(new Segment("\n", current));
                            } else if (result.reset) {
                                while (!stack.isEmpty()) {
                                    applyColorEffect(stack.pop(), segments);
                                }
                                current = baseStyle;
                            } else {
                                stack.push(new Frame(name, current, segments.size(), result.gradient, result.rainbow));
                                current = result.style;
                            }
                            i = end + 1;
                            continue;
                        }
                    }
                }
            }
            text.append(ch);
            i++;
        }
        flush(text, current, segments);
        while (!stack.isEmpty()) {
            applyColorEffect(stack.pop(), segments);
        }

        if (segments.size() == 1) {
            Segment only = segments.get(0);
            return Component.literal(only.text()).setStyle(only.style());
        }
        MutableComponent out = Component.empty();
        for (Segment segment : segments) {
            out.append(Component.literal(segment.text()).setStyle(segment.style()));
        }
        return out;
    }

    private static final class TagResult {
        Style style;
        List<TextColor> gradient;
        boolean rainbow;
        boolean newline;
        boolean reset;
    }

    private static TagResult openTag(String name, String[] parts, Style current, boolean safe) {
        TagResult r = new TagResult();
        r.style = current;
        switch (name) {
            case "b", "bold" -> r.style = current.withBold(true);
            case "i", "italic", "em" -> r.style = current.withItalic(true);
            case "u", "underline", "underlined" -> r.style = current.withUnderlined(true);
            case "st", "strikethrough" -> r.style = current.withStrikethrough(true);
            case "obf", "obfuscated" -> r.style = current.withObfuscated(true);
            case "br" -> r.newline = true;
            case "r", "reset" -> r.reset = true;
            case "c", "color", "colour" -> {
                TextColor color = parts.length > 1 ? parseColor(parts[1]) : null;
                if (color == null) {
                    return null;
                }
                r.style = current.withColor(color);
            }
            case "gr", "gradient" -> {
                List<TextColor> colors = new ArrayList<>();
                for (int k = 1; k < parts.length; k++) {
                    TextColor color = parseColor(parts[k]);
                    if (color != null) {
                        colors.add(color);
                    }
                }
                if (colors.isEmpty()) {
                    return null;
                }
                r.gradient = colors;
            }
            case "rb", "rainbow" -> r.rainbow = true;
            case "url", "link", "open_url" -> {
                if (safe || parts.length < 2) {
                    return null;
                }
                try {
                    r.style = current.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, parts[1]));
                } catch (IllegalArgumentException e) {
                    return null;
                }
            }
            case "hover" -> {
                if (safe || parts.length < 2) {
                    return null;
                }
                String hoverText = parts[parts.length - 1];
                r.style = current.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, parse(hoverText, Style.EMPTY, true)));
            }
            default -> {
                TextColor color = parseColor(name);
                if (color == null) {
                    return null;
                }
                r.style = current.withColor(color);
            }
        }
        return r;
    }

    private static TextColor parseColor(String value) {
        String v = value.trim().toLowerCase(Locale.ROOT);
        if (v.startsWith("#") && (v.length() == 7 || v.length() == 4)) {
            try {
                if (v.length() == 4) {
                    v = "#" + v.charAt(1) + v.charAt(1) + v.charAt(2) + v.charAt(2) + v.charAt(3) + v.charAt(3);
                }
                return TextColor.fromRgb(Integer.parseInt(v.substring(1), 16));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        switch (v) {
            case "grey" -> v = "gray";
            case "dark_grey" -> v = "dark_gray";
            case "orange" -> {
                return TextColor.fromRgb(0xFFA500);
            }
            case "pink" -> {
                return TextColor.fromRgb(0xFFC0CB);
            }
            default -> { }
        }
        ChatFormatting formatting = ChatFormatting.getByName(v);
        if (formatting != null && formatting.isColor()) {
            return TextColor.fromLegacyFormat(formatting);
        }
        return null;
    }

    private static void flush(StringBuilder text, Style style, List<Segment> segments) {
        if (!text.isEmpty()) {
            segments.add(new Segment(text.toString(), style));
            text.setLength(0);
        }
    }

    private static Frame popMatching(Deque<Frame> stack, String name) {
        if (name.isEmpty()) {
            return stack.pop();
        }
        for (Frame frame : stack) {
            if (sameTag(frame.name(), name)) {
                Frame popped;
                do {
                    popped = stack.pop();
                } while (popped != frame);
                return frame;
            }
        }
        return null;
    }

    private static boolean sameTag(String opened, String closed) {
        return opened.equals(closed) || canonical(opened).equals(canonical(closed));
    }

    private static String canonical(String name) {
        return switch (name) {
            case "b" -> "bold";
            case "i", "em" -> "italic";
            case "u", "underlined" -> "underline";
            case "st" -> "strikethrough";
            case "obf" -> "obfuscated";
            case "c", "colour" -> "color";
            case "gr" -> "gradient";
            case "rb" -> "rainbow";
            case "link", "open_url" -> "url";
            default -> name;
        };
    }

    /** Recolors the characters written inside a gradient / rainbow tag. */
    private static void applyColorEffect(Frame frame, List<Segment> segments) {
        if (frame.gradient() == null && !frame.rainbow()) {
            return;
        }
        List<Segment> inner = new ArrayList<>(segments.subList(frame.segmentStart(), segments.size()));
        int total = 0;
        for (Segment s : inner) {
            total += s.text().codePointCount(0, s.text().length());
        }
        if (total == 0) {
            return;
        }
        segments.subList(frame.segmentStart(), segments.size()).clear();
        int index = 0;
        for (Segment s : inner) {
            int[] cps = s.text().codePoints().toArray();
            for (int cp : cps) {
                float t = total == 1 ? 0f : (float) index / (total - 1);
                TextColor color = frame.rainbow() ? rainbow(t) : gradient(frame.gradient(), t);
                segments.add(new Segment(new String(Character.toChars(cp)), s.style().withColor(color)));
                index++;
            }
        }
    }

    private static TextColor rainbow(float t) {
        return TextColor.fromRgb(net.minecraft.util.Mth.hsvToRgb(t * 0.999f, 1f, 1f) & 0xFFFFFF);
    }

    private static TextColor gradient(List<TextColor> colors, float t) {
        if (colors.size() == 1) {
            return colors.get(0);
        }
        float scaled = t * (colors.size() - 1);
        int i = Math.min((int) scaled, colors.size() - 2);
        float local = scaled - i;
        int a = colors.get(i).getValue();
        int b = colors.get(i + 1).getValue();
        int r = Math.round(((a >> 16) & 0xFF) * (1 - local) + ((b >> 16) & 0xFF) * local);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - local) + ((b >> 8) & 0xFF) * local);
        int bl = Math.round((a & 0xFF) * (1 - local) + (b & 0xFF) * local);
        return TextColor.fromRgb((r << 16) | (g << 8) | bl);
    }

    /** Finds the closing '>' of a tag, skipping over quoted arguments. Returns -1 if none. */
    private static int findTagEnd(String s, int from) {
        char quote = 0;
        for (int k = from; k < s.length(); k++) {
            char c = s.charAt(k);
            if (quote != 0) {
                if (c == quote) {
                    quote = 0;
                }
            } else if (c == '\'' || c == '"') {
                quote = c;
            } else if (c == '>') {
                return k;
            } else if (c == '<') {
                return -1;
            }
        }
        return -1;
    }

    /** Splits "name:arg:'quoted:arg'" on colons outside quotes; strips the quotes. */
    private static String[] splitArgs(String body) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        char quote = 0;
        for (int k = 0; k < body.length(); k++) {
            char c = body.charAt(k);
            if (quote != 0) {
                if (c == quote) {
                    quote = 0;
                } else {
                    cur.append(c);
                }
            } else if (c == '\'' || c == '"') {
                quote = c;
            } else if (c == ':' && !(out.size() >= 1 && isUrlScheme(out, cur, body, k))) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(String[]::new);
    }

    /** Keeps "https://..." together when a url is written without quotes. */
    private static boolean isUrlScheme(List<String> out, StringBuilder cur, String body, int k) {
        String first = out.get(0).toLowerCase(Locale.ROOT);
        return (first.equals("url") || first.equals("link") || first.equals("open_url"))
            && body.startsWith("//", k + 1);
    }
}
