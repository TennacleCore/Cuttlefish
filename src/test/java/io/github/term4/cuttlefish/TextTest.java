package io.github.term4.cuttlefish;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.term4.cuttlefish.rule.Rule;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextTest {

    @Test
    void everythingHasAName() throws IOException {
        JsonObject text;
        try (var in = getClass().getResourceAsStream("/assets/cuttlefish/lang/en_us.json")) {
            text = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        Stream<String> rules = Rule.ids().stream().map(id -> "rule." + id);
        Stream<String> settings = Stream.of(Setting.values()).flatMap(s -> Stream.of(s.id(), s.id() + ".hint"));
        assertEquals(List.of(), Stream.concat(rules, settings).filter(key -> !text.has("cuttlefish." + key)).toList());
    }
}
