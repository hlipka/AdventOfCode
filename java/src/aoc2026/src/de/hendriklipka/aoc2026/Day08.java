package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocParseUtils;
import de.hendriklipka.aoc.AocPuzzle;

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.List;

public class Day08 extends AocPuzzle
{
    public static void main(String[] args)
    {
        new Day08().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        final List<String> config = data.getLines();
        String seed=AocParseUtils.parseStringFromString(config.getFirst(), "Seed: (\\w+)");
        int pwStart=AocParseUtils.parseIntFromString(config.get(1), "Password start: (\\d+)");
        int pwLen=AocParseUtils.parseIntFromString(config.get(2), "Password length: (\\d+)");
        return getPassword(seed, pwStart, pwLen);
    }

    private String getPassword(final String seed, final int pwStart, final int pwLen)
    {
        char[] password=new char[2*pwStart+2*pwLen]; // just to be sure
        System.arraycopy(seed.toCharArray(), 0, password, 0, seed.length());
        int len=seed.length();
        int pass=1;
        while (len<pwStart+pwLen)
        {
            for (int cnt=0;cnt<pass;cnt++)
            {
                final int to = len++;
                final int from=pass*2-cnt-2;
                password[to]=password[from];
            }
            pass++;
        }
        return new String(password,pwStart-1,pwLen);
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        return data.getLines();
    }
}
