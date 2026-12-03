package de.hendriklipka.aoc2026;

import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Position;
import de.hendriklipka.aoc.matrix.CharMatrix;

import java.io.IOException;

public class Day03 extends AocPuzzle
{
    public static void main(String[] args)
    {
        new Day03().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        CharMatrix map=data.getLinesAsCharMatrix(' ');
        return map.allMatchingPositions('#').stream().mapToInt(position -> isSquareAligned(position, map)).sum();
    }

    private int isSquareAligned(final Position position, final CharMatrix map)
    {
        int count=0;
        int col= position.col;
        int row= position.row;
        for (int co=col+1; co<map.cols(); co++)
        {
            if (map.at(row, co)=='#')
            {
                int d=co-col;
                final int r;
                if (map.at(row+d, col) == '#' && map.at(row+d, co) == '#')
                    count++;
            }
        }
        return count;
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        CharMatrix map=data.getLinesAsCharMatrix(' ');
        // this actually counts each square four times (one for each corner), so we divide at the end
        return map.allMatchingPositions('#').stream().mapToInt(position -> isSquare(position, map)).sum()/4;
    }

    private int isSquare(final Position position, final CharMatrix map)
    {
        int count=0;
        for (Position other: map.allMatchingPositions('#'))
        {
            if (!other.equals(position) && isSquare(position, other, map))
                count++;
        }
        return count;
    }

    private boolean isSquare(final Position position, final Position other, final CharMatrix map)
    {
        int dCol=other.col-position.col;
        int dRow=other.row-position.row;
        Position p3=other.updated(dCol, -dRow);
        Position p4=position.updated(dCol, -dRow);
        return map.at(p3)=='#' && map.at(p4)=='#';
    }
}
