package de.hendriklipka.aoc2026;

public class Day02 extends AocPuzzle {
    public static void main(String[] args)
    {
        new Day02().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        AocParseUtils.splitLineToInts("1,2");
        return data.getLines();
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        return data.getLines();
    }
}
