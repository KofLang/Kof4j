package dev.kof.compiler;

import dev.kof.compiler.lang.KofKeywords;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EditorGrammarKeywordsTest {

    @Test
    void grammarHighlightsEveryLexerKeyword() throws Exception {
        String grammar = Files.readString(Path.of("../editor/kof.tmLanguage.json"));
        List<String> missing = KofKeywords.MAP.keySet().stream()
                .filter(k -> !Pattern.compile("[(|]" + k + "[|)]").matcher(grammar).find())
                .toList();
        assertEquals(List.of(), missing,
                "editor/kof.tmLanguage.json does not highlight these lexer keywords");
    }
}
