package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocParseUtils;
import de.hendriklipka.aoc.AocPuzzle;

import java.io.IOException;
import java.util.*;

public class Day11 extends AocPuzzle
{
    SortedSet<long[]> ranges;

    public static void main(String[] args)
    {
        new Day11().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        List<String> instr=data.getLines();
        return runProgram(2026, instr);
    }

    private long runProgram(final long accStart, final List<String> instr)
    {
        long acc=accStart;
        for(String instrLine:instr)
        {
            acc=runInstr(instrLine, acc);
        }
        return acc;
    }

    private long runInstr(String line, final long acc)
    {
        if ( (line.contains(" if acc > ")))
        {
            long cmp=AocParseUtils.parseLongFromString(line, ".* if acc > (\\-?\\d+)");
            if ( acc<=cmp )
            {
                return acc;
            }
            line=line.substring(0, line.indexOf("if acc >")).trim();
        }
        else if ( (line.contains(" if acc < ")))
        {
            long cmp=AocParseUtils.parseLongFromString(line, ".* if acc < (\\-?\\d+)");
            if ( acc>=cmp )
            {
                return acc;
            }
            line=line.substring(0, line.indexOf("if acc <")).trim();
        }
        if ( line.startsWith("acc = acc + "))
        {
            long val=AocParseUtils.parseLongFromString(line, "acc = acc \\+ (\\-?\\d+)");
            return acc + val;
        }
        if ( line.contains("- acc"))
        {
            long val=AocParseUtils.parseLongFromString(line, "acc = (\\-?\\d+) \\- acc");
            return val - acc;
        }
        return 0;
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        List<Instruction> instr=data.getLines().stream().map(l->parseLine(l)).toList();
        // we go backwards through the program
        // the result must be '2026', so we can deduce the previous value of 'acc'
        // on each 'if', we can branch and calculate with the two possible versions of 'acc'
        // we store ranges of numbers instead of the values - there are too many of them
        // ranges are merged when feasible
        // ranges also can be split
        // 'ranges' always keeps the current values, we do not recurse here
        ranges=new TreeSet<>(Comparator.comparingLong(a->a[0]));
        addRange(ranges, new long[]{2026L, 2026L});

        addRange(ranges, new long[]{2026L, 2026L});
        simulate(instr, instr.size()-1); // start at the end
        return ranges.stream().mapToLong(r->
        {
            return Math.abs(r[1] - r[0]) + 1;
        }).sum();

        // 117498251089842 is too low
        //
    }

    private Instruction parseLine(String line)
    {
        boolean isAdd=line.contains("acc = acc + ");
        boolean hasCond=line.contains(" if acc ");
        boolean lessThan=true;
        long value;
        long cmp=0;
        if (hasCond)
        {
            lessThan = line.contains("if acc < ");
            if (lessThan)
                cmp=AocParseUtils.parseLongFromString(line, ".* if acc < (\\-?\\d+)");
            else
                cmp=AocParseUtils.parseLongFromString(line, ".* if acc > (\\-?\\d+)");
            line = line.substring(0, line.indexOf(" if acc ")).trim();
        }
        if (isAdd)
            value=AocParseUtils.parseLongFromString(line, "acc = acc \\+ (\\-?\\d+)");
        else
            value=AocParseUtils.parseLongFromString(line, "acc = (\\-?\\d+) \\- acc");
        return new Instruction(isAdd, hasCond, lessThan, value, cmp);
    }

    private void simulate(final List<Instruction> instr, final int lineNum)
    {
        int currentLine = lineNum;
        while (currentLine > -1)
        {
            final Instruction instruction = instr.get(currentLine--);
            System.out.println("do "+currentLine+" : "+instruction);
            System.out.println("ranges: "+ranges.size());
            doInstruction(instruction);
        }
    }
    private void doInstruction(Instruction instr)
    {
        final SortedSet<long[]> nextRanges =  new TreeSet<>(Comparator.comparingLong(a->a[1]));
        for (var previousRange:ranges)
        {
            // find out what happens to both the start and the end of the range
            // they might create a single number, or a pair of numbers
            // when both create a number, check that the distance is constant
            // if it is, we have a single new range
            // when the distance changes, we need to split
            // -> do this on the new range, there we can split according to the compare value, together with the add/subtract value?
            // when both create two numbers, we get two ranges (make sure both have the same distance, and its the same as the original)
            long nextStart=previousRange[0];
            long nextEnd=previousRange[1];
            long nextDiff=nextEnd-nextStart;
            List<Long> previousStarts=getNewAcc(nextStart, instr);
            List<Long> previousEnds=getNewAcc(nextEnd, instr);
            while ( !previousStarts.isEmpty() || !previousEnds.isEmpty())
            {
                Long start = null;
                Long end = null;
                if ( !previousStarts.isEmpty())
                {
                    start=previousStarts.removeFirst();
                }
                if (  !previousEnds.isEmpty())
                {
                    end=previousEnds.removeFirst();
                }
                if (null!=start && null!=end)
                {
                    if (end<start)
                    {
                        long h=end;
                        end=start;
                        start=h;
                    }
                    // when the new range is equal to, or smaller, than the original range, we keep the range
                    if (end-start<=nextDiff)
                    {
                            addRange(nextRanges, new long[]{start, end});
                    }
                    else // the range is larger, so there must be a split somewhere
                    {
                        if (instr.lessThan())
                        {
                            // these values go through the instruction unchanged (anything above or equal the compare value)
                            addRange(nextRanges, new long[]{instr.compare, end});
                            // these get handled
                            addRange(nextRanges, new long[]{start, Math.min(calculateNewAcc(end, instr), instr.compare-1)});
                            System.err.println("find split 1");
                        }
                        else
                        {
                            // these values go through the instruction unchanged (anything up to the compare value)
                            addRange(nextRanges, new long[]{start, instr.compare});
                            // these get handled
                            addRange(nextRanges, new long[]{Math.max(calculateNewAcc(start, instr), instr.compare+1), end});
                            System.err.println("find split 2");
                        }
                    }
                }
                else if (end==null)
                {
                    if (instr.lessThan)
                    {
                        addRange(nextRanges, new long[]{start, instr.compare-1}); // done
                        System.err.println("single 1");
                    }
                    else
                    {
                        addRange(nextRanges, new long[]{start, instr.compare}); // done?
                        System.err.println("single 2");
                    }
                }
                else if (start==null)
                {
                    if (instr.lessThan)
                    {
                        addRange(nextRanges, new long[]{calculateNewAcc(instr.compare, instr)-1, end});
                        System.err.println("single 3");
                    }
                    else
                    {
                        addRange(nextRanges, new long[]{instr.compare, end}); // done
                        System.err.println("single 4");
                    }
                }
                else // start is two numbers, end is one
                {
                    System.err.println("range split 2");

                }
            }
        }
        if (instr.hasCondition)
            mergeAndStoreRanges(ranges, nextRanges);
        else
        {
            ranges=nextRanges;
        }
    }

    private static void addRange(final SortedSet<long[]> nextRanges, final long[] start)
    {
        if ( start[0]<=start[1] )
            nextRanges.add(start);
        else
            nextRanges.add(new  long[]{start[1], start[0]});
    }

    private List<Long> getNewAcc(final long nextAcc, final Instruction instr)
    {
        List<Long> result=new ArrayList<>();
        if (!instr.hasCondition())
        {
            result.add(calculateNewAcc(nextAcc, instr));
            return result;
        }
        long previousAcc=calculateNewAcc(nextAcc, instr);
        if (!instr.lessThan)
        {
            // from the computation: can this actually happen, or does it always happen?
            if (previousAcc>instr.compare)
            {
                result.add(previousAcc);
            }
            if (nextAcc<=instr.compare)
            {
                result.add(nextAcc);
            }
        }
        else
        {
            // from the computation: can this actually happen, or does it always happen?
            if (previousAcc<instr.compare)
            {
                result.add(previousAcc);
            }
            if (nextAcc>=instr.compare)
            {
                result.add(nextAcc);
            }
        }

        return result;
    }

    private static void mergeAndStoreRanges(final SortedSet<long[]> ranges, final SortedSet<long[]> nextRanges)
    {
        ranges.clear();
        // now merge the ranges and add them to the actual result set
        long[] current= nextRanges.first();
        nextRanges.removeFirst();
        while (!nextRanges.isEmpty())
        {
            // check whether the next range overlaps the current one
            long[] next= nextRanges.first();
            if (current[1]+1>=next[0])
            {
                // ranges are ordered by their left side, so this is correct. The next range might be fully inside, so handle that
                current=new long[]{current[0], Math.max(current[1], next[1])};
                nextRanges.removeFirst();
                continue;
            }
            // if there is no overlap, add it
            addRange(ranges, current);
            // and grab the next one
            current=next;
            nextRanges.removeFirst();
        }
        // add the last one we looked at
        addRange(ranges, current);
    }

    private static long calculateNewAcc(final long currentAcc, final Instruction line)
    {
        long newAcc;
        if ( line.isAdd)
        {
            newAcc = currentAcc - line.value;
        }
        else
        {
            newAcc = line.value - currentAcc;
        }
        return newAcc;
    }

    private record Instruction(boolean isAdd, boolean hasCondition, boolean lessThan, long value, long compare)
    {
        @Override
        public String toString()
        {

            return (isAdd?("a = a + "+value):("a = "+value+" - a"))+
                   (hasCondition?(" if a "+(lessThan?"<":">")+" "+compare):"");
        }
    }
}
