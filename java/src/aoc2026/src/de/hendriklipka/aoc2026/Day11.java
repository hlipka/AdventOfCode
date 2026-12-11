package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocParseUtils;
import de.hendriklipka.aoc.AocPuzzle;

import java.io.IOException;
import java.util.HashSet;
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
        List<String> instr=data.getLines();
        // we go backwards through the program
        // the result must be '2026', so we can deduce the previous value of 'acc'
        // on each 'if', we can branch and calculate with the two possible versions of 'acc'
        // once we are at the start, we store the 'acc' value, so we can count how many of them we have
        Set<Long> accValues=new HashSet<>();
        simulate(instr, instr.size()-1, 2026L, accValues); // start at the end
        return accValues.size();
    }

    private void simulate(final List<String> instr, final int lineNum, final long currentAcc, final Set<Long> accValues)
    {
        if ( lineNum==-1)
        {
            accValues.add(currentAcc);
            return;
        }
        String line=instr.get(lineNum);
        if ( (line.contains(" if acc > ")))
        {
            long cmp=AocParseUtils.parseLongFromString(line, ".* if acc > (\\-?\\d+)");
            // from the computation: can this actually happen, or does it always happen?
            line=line.substring(0, line.indexOf("if acc >")).trim();
            long newAcc=getNewAcc(currentAcc, line);
            if ( currentAcc>=cmp && newAcc>=cmp)
            {
                simulate(instr, lineNum-1, currentAcc, accValues);
            }
            else if ( currentAcc>=cmp && newAcc<cmp)
            {
                simulate(instr, lineNum-1, newAcc, accValues);
                simulate(instr, lineNum-1, currentAcc, accValues);
            }
            else
            {
                simulate(instr, lineNum-1, newAcc, accValues);
            }
        }
        else if ( line.contains(" if acc < "))
        {
            long cmp=AocParseUtils.parseLongFromString(line, ".* if acc < (\\-?\\d+)");
            line=line.substring(0, line.indexOf("if acc <")).trim();
            long newAcc=getNewAcc(currentAcc, line);
            // from the computation: can this actually happen, or does it always happen?
            if ( currentAcc<cmp && newAcc<cmp)
            {
                simulate(instr, lineNum-1, currentAcc, accValues);
            }
            else if ( currentAcc<=cmp && newAcc>cmp)
            {
                simulate(instr, lineNum-1, newAcc, accValues);
                simulate(instr, lineNum-1, currentAcc, accValues);
            }
            else
            {
                simulate(instr, lineNum-1, newAcc, accValues);
            }
        }
        else
        {
            final long newAcc = getNewAcc(currentAcc, line);
            simulate(instr, lineNum - 1, newAcc, accValues);
        }
    }

    private static long getNewAcc(final long currentAcc, final String line)
    {
        long newAcc;
        if ( line.startsWith("acc = acc + "))
        {
            long val=AocParseUtils.parseLongFromString(line, "acc = acc \\+ (\\-?\\d+)");
            newAcc = currentAcc - val;
        }
        else if ( line.contains("- acc"))
        {
            long val=AocParseUtils.parseLongFromString(line, "acc = (\\-?\\d+) \\- acc");
            newAcc = -(currentAcc + val);
        }
        else
        {
            throw new IllegalArgumentException("unknown line: " + line);
        }
        return newAcc;
    }
}
