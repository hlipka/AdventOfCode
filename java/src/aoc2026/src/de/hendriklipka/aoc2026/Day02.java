package de.hendriklipka.aoc2026;

import de.hendriklipka.aoc.AocPuzzle;

import java.io.IOException;

public class Day02 extends AocPuzzle
{
    public static void main(String[] args)
    {
        new Day02().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        String prog=data.getLines().getFirst();
        int travel=0;
        String points="roygbv";
        int ofs=0; // at 'r'
        for (char c : prog.toCharArray())
        {
            while(true)
            {
                ofs++;
                travel++;
                if (ofs>=points.length())
                {
                    ofs=0;
                }
                if (c==points.charAt(ofs))
                {
                    break;
                }
            }
        }
        return travel;
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        String prog=data.getLines().getFirst();
        int countR=0;
        int countV=0;
        int countB=0;
        int countG=0;
        int countY=0;
        int countO=0;

        for (char c : prog.toCharArray())
        {
            switch (c)
            {
                case 'r': countR++;break;
                case 'v': countV++;break;
                case 'b': countB++;break;
                case 'g': countG++;break;
                case 'y': countY++;break;
                case 'o': countO++;break;
            }
        }
        // there is no 'y' in my program, but as long as there is only a single gap, and as longs as its not at the end, it does not matter, the formula
        // cancels out
        // (0-1)*6+6==-1, which reduces the next step effectively from 5 to 4
        // (when the gap is at the end, we get an additional '-1')
        return countR*6+
               (countV-1)*6+5+
               (countB-1)*6+5+
               (countG-1)*6+5+
               (countY-1)*6+5+
               (countO-1)*6+5;
    }
}
