/*Jacotest-Catalogue
name: benchmark-game-regex-redux
desc: Computer Language Benchmarks Game regex-redux benchmark performing regex matching and replacement using CompletableFuture.
keywords: benchmark, regex-redux, regex, CompletableFuture, List, Map
*/

/*
   The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   contributed by Francois Green
*/

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

//public class regexredux {
public class main {

    private static String pathInputFile = "regexredux-input5000000.datatxt";

    public static void main(String[] args) throws IOException {

        TimeHelper tm = new TimeHelper();
        tm.start();

        var baos = new ByteArrayOutputStream();
        {
            byte[] buf = FileUtilities.getAllBytes(pathInputFile);
            int count = buf.length;
            baos.write(buf, 0, count);
        }
        //final var input = baos.toString("US-ASCII");
        final var input = baos.toString();

        final var sequence = Pattern.compile(">.*\n|\n")
                .matcher(input).replaceAll("");

        final var replacements = CompletableFuture.supplyAsync(new Supplier<String>() {
            @Override
            public String get() {
                return Stream.of(
                        Map.entry("tHa[Nt]", "<4>"),
                        Map.entry("aND|caN|Ha[DS]|WaS", "<3>"),
                        Map.entry("a[NSt]|BY", "<2>"),
                        Map.entry("<[^>]*>", "|"),
                        Map.entry("\\|[^|][^|]*\\|", "-")
                ).reduce(sequence,
                        new BiFunction<String, Map.Entry<String, String>, String>() {
                            @Override
                            public String apply(String buffer, Map.Entry<String, String> entry) {
                                return Pattern.compile(entry.getKey())
                                        .matcher(buffer).replaceAll(entry.getValue());
                            }
                        },
                        new BinaryOperator<String>() {
                            @Override
                            public String apply(String first, String second) {
                                return first;
                            }
                        });
            }
        });
        tm.report("CompletableFuture.supplyAsync");
        tm.start();


        final var variants = List.of(
                "agggtaaa|tttaccct",
                "[cgt]gggtaaa|tttaccc[acg]",
                "a[act]ggtaaa|tttacc[agt]t",
                "ag[act]gtaaa|tttac[agt]ct",
                "agg[act]taaa|ttta[agt]cct",
                "aggg[acg]aaa|ttt[cgt]ccct",
                "agggt[cgt]aa|tt[acg]accct",
                "agggta[cgt]a|t[acg]taccct",
                "agggtaa[cgt]|[acg]ttaccct"
        );

        final var results = variants.parallelStream()
                .collect(Collectors.toMap(
                        new Function<String, String>() {
                            @Override
                            public String apply(String variant) {
                                return variant;
                            }
                        },
                        new Function<String, Long>() {
                            @Override
                            public Long apply(String variant) {
                                return Pattern.compile(variant)
                                        .matcher(sequence).results().count();
                            }
                        }));

       tm.report("variants.parallelStream");
       tm.start();
        
       for (final String variant : variants) {
            System.out.printf("%s %d%n", variant, results.get(variant));
        }

        System.out.println(input.length());
        System.out.println(sequence.length());
        System.out.println(replacements.join().length());

        tm.report("final prints");
        Checkers.theEnd(0);
    }

}
