package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocParseUtils;
import de.hendriklipka.aoc.AocPuzzle;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.ArrayList;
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
        final List<String> config = data.getLines();
        String seed=AocParseUtils.parseStringFromString(config.getFirst(), "Seed: (\\w+)");
        int pwStart=AocParseUtils.parseIntFromString(config.get(1), "Password start: (\\d+)");
        int pwLen=AocParseUtils.parseIntFromString(config.get(2), "Password length: (\\d+)");

        return getPasswordLong(seed, pwStart+100000000000000L, pwLen);
    }

    private String getPasswordLong(final String seed, final long pwStart, final long pwLen)
    {
        // first, calculate all the copy ranges until we are where the password is (somewhere around 14 million copies later)
        final List<Pair<Long, Long>> ranges = getCopyRanges(seed, pwStart, pwLen);

        // from there we can extract the password characters
        StringBuilder password= new StringBuilder();
        for (int i=0;i<pwLen;i++)
        {
            password.append(getPWChar(seed, pwStart + i, ranges));
        }
        return password.toString();
    }

    private static @NonNull List<Pair<Long, Long>> getCopyRanges(final String seed, final long pwStart, final long pwLen)
    {
        List<Pair<Long, Long>> ranges=new ArrayList<>(15000000);
        ranges.add(Pair.of(1L, (long) seed.length() + 1));
        int pass=1;
        long passStart;
        long passEnd=0;
        final int seedLen = seed.length();
        while (passEnd <= pwStart + pwLen)
        {
            passStart= seedLen + (pass * (pass - 1L)) / 2;
            passEnd= seedLen + (pass * (pass + 1L)) / 2;
            ranges.add(Pair.of(passStart+1, passEnd+1));
            pass++;
        }
        return ranges;
    }

    private char getPWChar(final String seed, final long position, final List<Pair<Long, Long>> ranges)
    {
        // find the copy range where the character actually comes from
        int pass=0;
        while (true)
        {
            long rangeStart=ranges.get(pass).getLeft();
            long rangeEnd=ranges.get(pass).getRight();
            if (position>=rangeStart && position<rangeEnd)
                break;
            pass++;
        }
        // if we are at the seed, return the character
        if (pass==0)
        {
            return seed.charAt((int)position-1);
        }
        // otherwise, find out from which position this characters was copies from
        final Pair<Long, Long> passRange = ranges.get(pass);
        long passStart=passRange.getLeft();
        long offset=position-passStart;
        long fromPos= (long) 2*pass - offset - 1;

        // and the retrieve _that_ characters
        return getPWChar(seed, fromPos, ranges);
    }
}
