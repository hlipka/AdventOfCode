package de.hendriklipka.aoc2026;

import de.hendriklipka.aoc.AocPuzzle;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;

public class Day01 extends AocPuzzle
{
    public static void main(String[] args)
    {
        new Day01().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        final ArrayList<Map.Entry<Integer, Integer>> counts = countThings();
        final List<Map.Entry<Integer, Integer>> counts2 = counts.stream().sorted((t0, t1) -> -Integer.compare(t0.getValue(), t1.getValue())).limit(3).toList();

        return counts2.get(0).getKey()*counts2.get(1).getKey()*counts2.get(2).getKey();
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        final ArrayList<Map.Entry<Integer, Integer>> counts = countThings();
        final List<Map.Entry<Integer, Integer>> counts2 = counts.stream().sorted(Comparator.comparingInt(Map.Entry::getValue)).limit(3).toList();

        return counts2.get(0).getKey()*counts2.get(1).getKey()*counts2.get(2).getKey();
    }

    private @NonNull ArrayList<Map.Entry<Integer, Integer>> countThings() throws IOException
    {
        final List<Integer> nums = data.getLinesAsInt();
        Map<Integer, Integer> map = new HashMap<>();
        for (int num : nums)
        {
            if (!map.containsKey(num))
            {
                map.put(num, 1);
            }
            else {
                map.put(num, map.get(num) + 1);
            }
        }
        ArrayList<Map.Entry<Integer, Integer>> counts=new ArrayList<>(map.entrySet());
        return counts;
    }
}
