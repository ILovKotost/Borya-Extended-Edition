package net.donila.friend.talk;

import java.util.Objects;
import java.util.regex.Pattern;

/** Final guard for player-facing AI text. It deliberately rejects malformed/technical output. */
public final class AiTextSanitizer {
    private static final Pattern CJK = Pattern.compile("[\\u3040-\\u30FF\\u3400-\\u4DBF\\u4E00-\\u9FFF\\uAC00-\\uD7AF\\uF900-\\uFAFF]");
    private static final Pattern CYRILLIC_WORD_COLON = Pattern.compile("(?<=[А-Яа-яЁё]):(?=[А-Яа-яЁё])");
    private static final Pattern JSON_FIELD = Pattern.compile("(?is)(?:\\{\\s*)?\\\"(?:action|reply|tool_calls|arguments|reasoning|analysis)\\\"\\s*:");
    private static final Pattern BARE_FIELD = Pattern.compile("(?is)(?:^|\\s)(?:action|reply|tool_calls|arguments|reasoning|analysis)\\s*:");
    private static final Pattern CONTROL_MARKUP = Pattern.compile("(?is)(?:<\\|/?(?:assistant|system|user|im_start|im_end|analysis|think)[^>]*>|```|<\\/?(?:think|analysis|tool|div|span|script)[^>]*>)");
    private static final Pattern CODE_MARKERS = Pattern.compile("(?is)(?:^|\\s)(?:function\\s+|const\\s+|let\\s+|var\\s+|public\\s+(?:class|static)|import\\s+java\\.|return\\s+[^.!?]{0,80};|\\w+\\s*=>)");
    private static final Pattern ROLE_BREAK = Pattern.compile("(?iu)(?:^|(?<=[.!?])\\s*)(?:боря[!,:]?\\s*)?(?:я (?:боря[, ]+)?(?:твой )?(?:верный )?(?:игровой )?(?:помощник|спутник|ии|нейросеть)|(?:твой )?(?:верный )?(?:игровой )?спутник в мире minecraft|(?:твой )?(?:игровой )?помощник в этой игре|я всего лишь (?:игровой )?спутник|в (?:этом )?(?:виртуальном|игровом) мире|в мире minecraft|так в minecraft (?:нельзя|невозможно)|как (?:игровой )?помощник)[^.!?]*(?:[.!?]|$)");

    private AiTextSanitizer() {}

    public static String clean(String source) {
        String text = Objects.requireNonNullElse(source, "").strip();
        if (text.isEmpty()) return "";
        if (CJK.matcher(text).find()) return "";
        if (CONTROL_MARKUP.matcher(text).find() || JSON_FIELD.matcher(text).find() || BARE_FIELD.matcher(text).find() || CODE_MARKERS.matcher(text).find()) return "";
        if (text.startsWith("{") || text.startsWith("[") || text.startsWith("<")) return "";

        text = ROLE_BREAK.matcher(text).replaceAll(" ").strip();
        if (text.isEmpty()) return fallback();
        text = text.replace('\u0000', ' ').replace('\uFEFF', ' ');
        text = CYRILLIC_WORD_COLON.matcher(text).replaceAll(" ");
        text = text.replaceAll(";\\s*(?=[а-яё])", ", ");
        text = text.replaceAll(";\\s*(?=[А-ЯЁ])", ". ");
        text = text.replaceAll("\\s+([,.;:!?])", "$1");
        text = text.replaceAll("([,;:])(?=\\S)", "$1 ");
        text = text.replaceAll(",\\s*,+", ",");
        text = text.replaceAll(";{2,}", ";");
        text = text.replaceAll("[!?]{3,}", "!!");
        text = text.replaceAll("\\.{4,}", "...");
        text = text.replaceAll("\\s{2,}", " ").strip();

        if (text.isEmpty() || CJK.matcher(text).find() || JSON_FIELD.matcher(text).find() || BARE_FIELD.matcher(text).find()) return "";
        return DialogueHistory.clean(text, 1000);
    }

    public static String fallback() {
        return "Ой, я запутался. Повтори, пожалуйста?";
    }
}
