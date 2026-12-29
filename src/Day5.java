import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day5 {
    private final String filePath;
    private final List<Long> seeds = new ArrayList<>();
    private final List<List<long[]>> maps = new ArrayList<>();

    public Day5(String filePath) {
        this.filePath = filePath;
        readFile();
    }

    private void readFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            List<long[]> map = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                Pattern pattern = Pattern.compile("([a-z\\-]+) map:");
                if (line.startsWith("seeds: ")) {
                    seeds.addAll(Arrays.stream(line.replace("seeds: ", "").split(" ")).map(Long::valueOf).toList());
                } else if (!line.isBlank()) {
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.matches()) {
                        map = new ArrayList<>();
                        maps.add(map);
                    } else {
                        map.add(Arrays.stream(line.split(" ")).mapToLong(Long::parseLong).toArray());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        } catch (IOException e) {
            System.out.println("I/O error!");
        }
    }

    public long test() {
        return test(seeds);
    }

    public long test(List<Long> seeds) {
        var test = seeds.stream().map(seed -> {
            long number = seed;
            for (List<long[]> map : maps) {
                for (long[] line : map) {
                    if (number >= line[1] && number < line[1] + line[2]) {
                        number = line[0] + number - line[1];
                        break;
                    }
                }
            }
            return number;
        }).toList();
        return test.stream().mapToLong(e -> e).min().orElse(0);
    }

    public Map<Long, Long> test2(Map<Long, Long> result, Integer index) {
        Map<Long, Long> result2 = new HashMap<>();
        List<long[]> map = maps.get(index).stream().sorted(Comparator.comparingLong(a -> a[1])).toList();

        for (var r : result.entrySet()) {
            var key = r.getKey();
            var value = r.getValue();
            for (long[] line : map) {
                if (line[1] >= key && line[1] < key + value) {
                    if (line[1] > key) {
                        result2.put(key, line[1] - key);
                        value = key + value - line[1];
                        key = line[1];
                    }
                    if (line[2] < value) {
                        result2.put(key, line[2]);
                        key += line[2];
                        value -= line[2];
                    }
                    result2.put(key, value);
                    var t = 1;
                }
                else if (key > line[1] && key < line[1] + line[2]) {
                    if  (key + value <= line[1] + line[2]) {
                        result2.put(key, value);
                    } else {
                        result2.put(key, line[1] + line[2] - key);
                        result2.put(line[1] + line[2], key + value - line[1] - line[2]);
                    }
                    var t = 2;
                }
                else if (key + value < line[1]) {
                    result2.put(key, value);
                    break;
                } else if (line[1] + line[2] < key && line == map.getLast()) {
                    result2.put(key, value);
                }
            }
        }

        result2 = result2.entrySet().stream().collect(Collectors.toMap(
                e -> map.stream().filter(m -> e.getKey() >= m[1] && e.getKey() < m[1] + m[2]).findFirst().map(e2 -> e2[0] - e2[1] + e.getKey()).orElse(e.getKey()),
                Map.Entry::getValue
        ));
        if (++index < maps.size()) {
            return test2(result2, index);
        } else {
            return result2;
        }
    }

    public long test2() {
        var min = Long.MAX_VALUE;
        Map<Long, Long> result = new HashMap<>();
        long max = 0L;
        for (int i = 0; i < seeds.size(); i += 2) {
            if (seeds.get(i) + seeds.get(i + 1) > max) {
                max = seeds.get(i) + seeds.get(i + 1);
            }
        }
        result.put(0L, max);
        Map<Long, Long> yep = test2(result, 0);
        List<long[]> yep2 = yep.entrySet().stream().map(e -> new long[]{e.getKey(), e.getValue(), e.getKey()}).toList();
        for (var map : maps.reversed()) {
            yep2 = yep2.stream().map(e -> {
                e[2] = map.stream().filter(m -> e[2] >= m[0] && e[2] < m[0] + m[2]).findFirst().map(e2 -> e2[1] - e2[0] + e[2]).orElse(e[2]);
                return e;
            }).toList();
        };

        for (var y : yep2) {
            for (int i = 0; i < seeds.size(); i += 2) {
                if (y[2] >= seeds.get(i) && y[2] < seeds.get(i) + seeds.get(i + 1)) {
                    if (y[0] < min) {
                        min = y[0];
                    }
                }
            }
        }

        return min;
    }
}
