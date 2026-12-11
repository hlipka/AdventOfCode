package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocParseUtils;
import de.hendriklipka.aoc.AocPuzzle;
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public class Day11 extends AocPuzzle
{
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
        // once we are at the start, we store the 'acc' value, so we can count how many of them we have
        Set<Long> accValues=new LongOpenHashBigSet();
        simulate(instr, instr.size()-1, 2026L, accValues); // start at the end
        System.out.println(accValues);
        return accValues.size();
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

    private void simulate(final List<Instruction> instr, final int lineNum, final long nextAcc, final Set<Long> accValues)
    {
        if ( lineNum==-1)
        {
            System.out.println("add "+nextAcc);
            accValues.add(nextAcc);
            if (accValues.size()%1000000==0)
            {
                System.out.println(accValues.size()+" values found so far");
            }
            return;
        }
        Instruction line=instr.get(lineNum);
        System.out.println("acc="+nextAcc+" -> "+line+" @ "+lineNum);
        if ( line.hasCondition)
        {
            long previousAcc=getNewAcc(nextAcc, line);
            if (!line.lessThan)
            {
                // from the computation: can this actually happen, or does it always happen?
                if (previousAcc>line.compare)
                {
                    simulate(instr, lineNum-1, previousAcc, accValues);
                }
                if (nextAcc<=line.compare)
                {
                    simulate(instr, lineNum-1, nextAcc, accValues);
                }
            }
            else
            {
                // from the computation: can this actually happen, or does it always happen?
                if (previousAcc<line.compare)
                {
                    simulate(instr, lineNum-1, previousAcc, accValues);
                }
                if (nextAcc>=line.compare)
                {
                    simulate(instr, lineNum-1, nextAcc, accValues);
                }
            }
        }
        else
        {
            final long newAcc = getNewAcc(nextAcc, line);
            simulate(instr, lineNum - 1, newAcc, accValues);
        }
    }

    private static long getNewAcc(final long currentAcc, final Instruction line)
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
    }
}
