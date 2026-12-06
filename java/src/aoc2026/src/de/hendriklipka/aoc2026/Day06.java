package de.hendriklipka.aoc2026;

import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Direction;
import de.hendriklipka.aoc.Position;
import de.hendriklipka.aoc.matrix.IntMatrix;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;

public class Day06 extends AocPuzzle
{
    public static void main(String[] args)
    {
        new Day06().doPuzzle(args);
    }

    Map<Integer, List<Integer>> wires=new HashMap<>();
    List<Integer> corners=new ArrayList<>();
    int wiresPerSide;

    @Override
    protected Object solvePartA() throws IOException
    {
        final IntMatrix lights = buildGrid();

        int num= wiresPerSide / 2;

        return lights.at(num,num);
    }

    private @NonNull IntMatrix buildGrid() throws IOException
    {
        wires=new HashMap<>();
        corners=new ArrayList<>();
        data.getLines().forEach(this::parseLine);

        // parse all wires first
        for (Map.Entry<Integer, List<Integer>> entry : wires.entrySet())
        {
            if (entry.getValue().size()==2)
            {
                corners.add(entry.getKey());
            }
        }
        // find length of a side - count the lights with 3 wires, we know this is a square
        wiresPerSide =(int)(wires.values().stream().filter(l->l.size()==3).count()/4)+1;
        // build a grid from what we now know
        IntMatrix lights=new IntMatrix(wiresPerSide + 1, wiresPerSide + 1, -1);
        Set<Integer> seen=new HashSet<>();
        int firstCorner= corners.getFirst();
        corners.removeFirst(); // make we sure the loop below does not stop on that value
        int current=firstCorner;
        int previous=wires.get(firstCorner).getFirst();
        int pos=0;
        // fill in the first row - find all side wires until the next corner
        while (true)
        {
            lights.set(0, pos,current);
            seen.add(current);
            if (corners.contains(current))
            {
                break;
            }
            int next=getNextSide(current, previous);
            pos++;
            previous=current;
            current=next;
        }
        // fill in the rest of the grid, using the values from the first row as known values
        for (int row = 1; row <= wiresPerSide; row++)
        {
            for (int col = 0; col <= wiresPerSide; col++)
            {
                // find out what we know
                final List<Integer> neighbours = getKnownNeighbours(row, col, lights);
                List<Integer> candidate=null;
                // found out what light(s) these neighbours have in common, and which is also not handled before
                for (int c: neighbours)
                {
                    if (candidate==null)
                    {
                        candidate=wires.get(c);
                    }
                    else
                    {
                        candidate= ListUtils.intersection(candidate,wires.get(c));
                    }
                }
                candidate=candidate.stream().filter(i->!seen.contains(i)).toList();
                lights.set(row, col, candidate.getFirst());
                seen.add(candidate.getFirst());
            }
        }
        return lights;
    }

    private static @NonNull List<Integer> getKnownNeighbours(final int row, final int col, final IntMatrix lights)
    {
        List<Integer> neighbours=new ArrayList<>();
        Position p=new Position(row, col);
        for (Direction d:Direction.values())
        {
            Position p2=p.updated(d);
            if (lights.in(p2))
            {
                int other= lights.at(p2);
                if (other>0)
                {
                    neighbours.add(other);
                }
            }
        }
        return neighbours;
    }

    private int getNextSide(final int current, final int previous)
    {
        // find the one wire to a light with 2 or 3 wires, skipping the previous one
        for(int w: wires.get(current))
        {
            if (w==previous)
                continue;

            if (wires.get(w).size()<4)
                return w;
        }
        return 0;
    }

    private void parseLine(final String line)
    {
        int from=Integer.parseInt(StringUtils.substringBefore(line, "-"));
        String other=StringUtils.substringAfter(line, "-");
        String[] toWires=StringUtils.split(other, ",", -1);
        List<Integer> wireList=new ArrayList<>();
        for (String w1 : toWires)
        {
            wireList.add(Integer.parseInt(w1.trim()));
        }
        if (wires.containsKey(from))
        {
            wires.get(from).addAll(wireList);
        }
        else
        {
            wires.put(from, wireList);
        }
        for (String w1 : toWires)
        {
            Integer to=Integer.parseInt(w1.trim());
            if (wires.containsKey(to))
            {
                wires.get(to).add(from);
            }
            else
            {
                final List<Integer> list=new ArrayList<>();
                list.add(from);
                wires.put(to, list);
            }
        }
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        final IntMatrix lights = buildGrid();

        Position p1,p2,p3;
        int match=2026;
        if (isExample)
        {
            p1=new Position(11,20);
            p2=new Position(10,22);
            p3=new Position(12,20);
            match=7;
        }
        else
        {
            p1=new Position(47,30);
            p2=new Position(29,59);
            p3=new Position(56,35);
        }

        // check all variations
        for (IntMatrix t: lights.getTransformations())
        {
            Position a1=t.allMatchingPositions(1).get(0);
            Position a2=t.allMatchingPositions(2).get(0);
            Position a3=t.allMatchingPositions(3).get(0);
            // find out how our targets are shifted within this transformation
            final Pair<Integer, Integer> d1 = a1.diff(p1);
            final Pair<Integer, Integer> d2 = a2.diff(p2);
            final Pair<Integer, Integer> d3 = a3.diff(p3);
            // if the all line oup
            if (d1.equals(d2) && d1.equals(d3))
            {
                // find the target, shift it as well and report the result
                Position p=t.allMatchingPositions(match).get(0);
                p=p.updated(d1.getLeft(), d1.getRight());
                return ""+p.row+","+p.col;
            }
        }

        return "---";
    }
}
