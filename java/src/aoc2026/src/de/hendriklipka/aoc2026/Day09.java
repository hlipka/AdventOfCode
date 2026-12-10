package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Direction;
import de.hendriklipka.aoc.Position;
import de.hendriklipka.aoc.matrix.CharMatrix;
import de.hendriklipka.aoc.matrix.IntMatrix;
import org.apache.commons.lang3.tuple.Pair;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class Day09 extends AocPuzzle
{
    private static final char[] TILES={'J','7','L','F', '-','|'};
    private int lastColor;

    private static final int UNKNOWN=0;

    public static void main(String[] args)
    {
        new Day09().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        CharMatrix grid=data.getLinesAsCharMatrix('#');
        fillInGrid(grid);
        if (isExample)
        {
            grid.print();
        }
        return calculateCost(grid);
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        CharMatrix grid=data.getLinesAsCharMatrix('#');
        // fill in all tiles we can to get some starting data (it also reduces the number of damaged tiles)
        fillInGrid(grid);
        // basic:
        // find all path belonging together, and number them
        // so each tile has a path number attached
        // when running the logic from part A, we must avoid connecting tiles with the same path number together
        // this gives us additional restrictions, so we can solve more tiles
        // do this until the last tile closes the final path
        IntMatrix colors=new IntMatrix(grid.rows(), grid.cols(), UNKNOWN);
        fillInColors(grid, colors);
        solveGrid(grid, colors);
        return calculateCost(grid);
    }

    private void solveGrid(final CharMatrix grid, final IntMatrix colors)
    {
        // additional rules to part A:
        // when a tile has a single connection to a colored tile, with the correct orientation, we can color it as well
        // (the neighbour must be an actual trace)
        // when checking which tiles can go into a spot, we also consider colors - we can never connect to the same color
        // when placing a tile, it needs to get a color as well
        // when a tile connects two colors, one of them gets re-numbered (lets say the higher one to the lower number)
        // when only a single tile is left to fill, do not consider the colors and just connect them

        System.out.println("tiles to look at: "+ grid.allMatchingPositions('.').size());
        int count=0;
        while(true)
        {
            count++;
            // first, color the grid
            grid.allPositions().forEach(p ->colorPosition(grid, colors, p));
            // next, see which tracks we can place because we now have more limits
            if (!(boolean) grid.allPositions().stream().map(p -> handlePosition(grid, colors, p)).reduce(false, (a, b) -> a || b))
            {
                break;
            }
        }
        // now should have only tiles of the last color left
        final List<Position> remaining = grid.allMatchingPositions('.');
        int maxColor=remaining.stream().mapToInt(colors::at).max().orElse(42);
        if (maxColor>1)
        {
            System.out.println("no solution, multiple paths left tiles left");
        }
        else // we might have multiple tiles left to place, but they are _all_ for the one trace we need
        {
            for (var p: remaining)
            {
                // fill in the last tile - there should only be one fitting
                final char cUp = grid.at(p.updated(Direction.UP));
                final char cDown = grid.at(p.updated(Direction.DOWN));
                final char cLeft = grid.at(p.updated(Direction.LEFT));
                final char cRight = grid.at(p.updated(Direction.RIGHT));
                for (char t : TILES)
                {
                    // can we technically place this tile here?
                    if (!checkReplacement(t, cUp, cDown, cLeft, cRight))
                    {
                        continue;
                    }
                    grid.set(p, t);
                    break;
                }
            }
        }
        System.out.println("rounds needed: "+count);
    }

    private void colorPosition(final CharMatrix grid, final IntMatrix colors, final Position p)
    {
        if (colors.at(p)!=UNKNOWN)
            return;
        int targetColor=UNKNOWN;
        for (var d: Direction.values())
        {
            Position n=p.updated(d);
            if (colors.at(n)==UNKNOWN)
                continue;
            Pair<Position, Position> exits=getExitsForTile(grid.at(n), n);
            if (exits==null)
                continue;
            if (exits.getLeft().equals(p) || exits.getRight().equals(p))
            {
                // first found color - keep it
                if (targetColor==UNKNOWN)
                    targetColor=colors.at(n);
                // any other color will the set this to -2
                else if (targetColor!=colors.at(n))
                    targetColor=-2;
            }
        }
        if (targetColor>UNKNOWN)
        {
            colors.set(p, targetColor);
        }
    }

    private Pair<Position, Position> getExitsForTile(final char at, final Position n)
    {
        return switch(at)
        {
            case '-'-> Pair.of(n.updated(Direction.LEFT), n.updated(Direction.RIGHT));
            case '|'-> Pair.of(n.updated(Direction.UP), n.updated(Direction.DOWN));
            case 'L'-> Pair.of(n.updated(Direction.UP), n.updated(Direction.RIGHT));
            case '7'-> Pair.of(n.updated(Direction.LEFT), n.updated(Direction.DOWN));
            case 'J'-> Pair.of(n.updated(Direction.LEFT), n.updated(Direction.UP));
            case 'F'-> Pair.of(n.updated(Direction.DOWN), n.updated(Direction.RIGHT));
            default->null;
        };
    }

    private boolean handlePosition(final CharMatrix grid, final IntMatrix colors, final Position p)
    {
        if (grid.at(p) != '.')
            return false;
        char newTile=' ';
        for (char t: TILES)
        {
            if (canBePlacedAt(grid, colors, p, t))
            {
                if (newTile==' ')
                    newTile=t;
                else // we have multiple tile candidates
                    return false;
            }
        }
        if (newTile==' ')
            return false;

        // get the colors of the connected tiles (if any)
        final Pair<Position, Position> exits = getExitsForTile(newTile, p);
        if (null==exits)
        {
            throw new IllegalStateException("no exits for " + p+", tile was "+newTile);
        }
        // get their colors
        final int leftColor = colors.at(exits.getLeft());
        final int rightColor = colors.at(exits.getRight());
        final char leftTile = grid.at(exits.getLeft());
        final char rightTile = grid.at(exits.getRight());

        // we only place a tile when we can determine its color
        if ( (UNKNOWN==leftColor && UNKNOWN==rightColor))
            return false;

        grid.set(p, newTile);

        // we cannot connect the same color, this does not allow us to place a tile
        if (leftColor==rightColor)
        {
            throw new IllegalStateException("must never join the same colored paths");
        }
        // we placed a tile without directly connection, but have two known colors
        if ( leftTile=='.' && rightTile=='.')
        {
            // make this a new trace with its new color (so we can later fill the gaps
            // left and right - when we re-use colors this can look like a loop)
            colors.set(p, lastColor++);
        }
        // if only one color is available, this is the one we use
        else if (UNKNOWN == leftColor || UNKNOWN == rightColor )
        {
            if (colors.at(p)==UNKNOWN) // no color assigned
            {
                // see which one is actually set here
                if (UNKNOWN!=leftColor)
                {
                    colors.set(p, leftColor);
                }
                else
                {
                    colors.set(p, rightColor);
                }
            }
        }
        // did we actually connect traces?
        else
        {
            if (leftTile != '.' && rightTile != '.')
            {
                int target=Math.min(leftColor, rightColor);
                // join them, use the smaller color number (so we end up at 1)
                for (var np:colors.allMatchingPositions(Math.max(leftColor, rightColor)))
                {
                    colors.set(np, target);
                }
                colors.set(p, target);
            }
            else // one of them is not a trace, take the color from the trace
            {
                if (leftTile != '.')
                {
                    colors.set(p, leftColor);
                }
                else
                {
                    colors.set(p, rightColor);
                }
            }
        }
        return true;
    }

    private boolean canBePlacedAt(final CharMatrix grid, final IntMatrix colors, final Position p, final char t)
    {
        final char cUp = grid.at(p.updated(Direction.UP));
        final char cDown = grid.at(p.updated(Direction.DOWN));
        final char cLeft = grid.at(p.updated(Direction.LEFT));
        final char cRight = grid.at(p.updated(Direction.RIGHT));

        // can we technically place this tile here?
        if (!checkReplacement(t, cUp, cDown, cLeft, cRight))
        {
            return false;
        }
        // yes -> check for colors
        final Pair<Position, Position> exits = getExitsForTile(t, p);
        // get their colors
        final int leftColor = colors.at(exits.getLeft());
        final int rightColor = colors.at(exits.getRight());

        // when we connect to the _same_ color, we would have a loop
        // so they must be different, or one must not be set (pointing into a damaged tile)
        return leftColor != rightColor || leftColor == UNKNOWN;

    }

    private void fillInColors(final CharMatrix grid, final IntMatrix colors)
    {
        lastColor=UNKNOWN+1;
        lookForPaths(grid, colors, '-', Direction.LEFT, Direction.RIGHT);
        lookForPaths(grid, colors, '|', Direction.UP, Direction.DOWN);
        lookForPaths(grid, colors, 'L', Direction.UP, Direction.RIGHT);
        lookForPaths(grid, colors, 'J', Direction.UP, Direction.LEFT);
        lookForPaths(grid, colors, '7', Direction.DOWN, Direction.LEFT);
        lookForPaths(grid, colors, 'F', Direction.DOWN, Direction.RIGHT);
    }

    private void lookForPaths(final CharMatrix grid, final IntMatrix colors, final char tile, final Direction dir1, final Direction dir2)
    {
        for (var pos: grid.allMatchingPositions(tile))
        {
            if (colors.at(pos)!=UNKNOWN)
                continue;
            if (grid.at(pos.updated(dir1)) == '.')
            {
                colorAPath(grid, colors, pos, dir2);
            }
            if (grid.at(pos.updated(dir2)) == '.')
            {
                colorAPath(grid, colors, pos, dir1);
            }
        }
    }

    private void colorAPath(CharMatrix grid, final IntMatrix colors, final Position pos, final Direction direction)
    {
        int color=lastColor++;
        colors.set(pos, color);
        Position currentPos = pos.updated(direction);
        Direction currentDir=direction;
        while (true)
        {
            final char c = grid.at(currentPos);
            // follow the trace until we find a damaged tile, and color all tiles we find on the way
            if (c=='.')
                break;
            colors.set(currentPos, color);
            currentDir = getNextDir(c, currentDir, currentPos);
            currentPos=currentPos.updated(currentDir);
        }
    }


    // we stepped onto 'pos' in 'dir, and the tile here is 'c' - what is the new direction we need to go?
    private static Direction getNextDir(final char c, Direction dir, final Position pos)
    {
        switch (c)
        {
            case '|': return dir;
            case '-': return dir;
            case 'L': if (dir == Direction.DOWN) return Direction.RIGHT; else return Direction.UP;
            case '7': if (dir == Direction.UP) return Direction.LEFT; else return Direction.DOWN;
            case 'F': if (dir == Direction.UP) return Direction.RIGHT; else return Direction.DOWN;
            case 'J': if (dir == Direction.DOWN) return Direction.LEFT; else return Direction.UP;
            default: throw new IllegalStateException("at " + pos + ", facing " + dir + ", invalid tile: " + c);
        }
    }

    private long calculateCost(final CharMatrix grid)
    {
        return grid.allPositions().stream().mapToLong(p -> getPositionCost(grid, p)).sum();
    }

    private static long getPositionCost(final CharMatrix grid, final Position p)
    {
        long factor= 1 + p.row + 1000L * p.col;
        return factor * switch(grid.at(p))
        {
           case '|'->2;
           case '-'->3;
           case 'F'->5;
           case '7'->7;
           case 'L'->11;
           case 'J'->13;
           default -> 0;
        };
    }

    private void fillInGrid(final CharMatrix grid)
    {
        int count=0;
        while(true)
        {
            count++;
            if (!(boolean) grid.allPositions().stream().map(p -> replacePosition(grid, p)).reduce(false, (a, b) -> a || b))
            {
                break;
            }
        }
        System.out.println("rounds: "+count);
    }

    private boolean replacePosition(final CharMatrix grid, final Position p)
    {
        // already taken
        if (grid.at(p) != '.')
            return false;
        // more than 2 obstructions, this is a dead end;
        final int obstructions = obstructions(grid, p);
        if (obstructions > 2)
            return false;
        // 3 or more unknown neighbors, so we cannot decide
        final int unknown=unknown(grid, p);
        if (unknown>2)
            return false;
        // 2 obstructions -> we should be able to find something here
        if (obstructions==2)
        {
            return replaceWithTwoObs(grid, p);
        }
        // check what else we could add here
        // we have at most 1 obstruction next to us
        for (char t: TILES)
        {
            if (canAdd(grid, p, t))
                return true;
        }
        return false;
    }

    private boolean replaceWithTwoObs(final CharMatrix grid, final Position p)
    {
        if (grid.at(p.updated(Direction.UP)) == '#')
        {
            if (grid.at(p.updated(Direction.DOWN)) == '#')
            {
                return canAdd(grid, p, '-');
            }
            if (grid.at(p.updated(Direction.RIGHT)) == '#')
            {
                return canAdd(grid, p, '7');
            }
            return canAdd(grid, p, 'F'); // must be LEFT
        }
        else if (grid.at(p.updated(Direction.RIGHT)) == '#')
        {
            if (grid.at(p.updated(Direction.DOWN)) == '#')
            {
                return canAdd(grid, p, 'J');
            }
            return canAdd(grid, p, '|'); // must be LEFT

        }
        else // must be DOWN+LEFT now
        {
            return canAdd(grid, p, 'L'); // must be LEFT
        }
    }

    private boolean canAdd(final CharMatrix grid, final Position p, final char c)
    {
        final char cUp = grid.at(p.updated(Direction.UP));
        final char cDown = grid.at(p.updated(Direction.DOWN));
        final char cLeft = grid.at(p.updated(Direction.LEFT));
        final char cRight = grid.at(p.updated(Direction.RIGHT));
        final boolean canReplace = checkReplacement(c, cUp, cDown, cLeft, cRight);
        int replaceCount=0;
        for (char t: TILES)
        {
            if (checkReplacement(t, cUp, cDown, cLeft,
                    cRight))
            {
                replaceCount++;
            }
        }
        if (canReplace && replaceCount==1)
        {
            grid.set(p, c);
            return true;
        }
        return false;
    }

    private boolean checkReplacement(final char c, final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        return switch (c)
        {
            case '-' -> checkHori(cUp, cDown, cLeft, cRight);
            case '|' -> checkVert(cUp, cDown, cLeft, cRight);
            case 'F' -> checkF(cUp, cDown, cLeft, cRight);
            case 'J' -> checkJ(cUp, cDown, cLeft, cRight);
            case 'L' -> checkL(cUp, cDown, cLeft, cRight);
            case '7' -> check7(cUp, cDown, cLeft, cRight);
            default -> false;
        };
    }


    private boolean checkHori(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp == '|') return false;
        if (cUp == '7') return false;
        if (cUp == 'F') return false;
        if (cDown == '|') return false;
        if (cDown == 'L') return false;
        if (cDown == 'J') return false;
        if (cLeft != '-' && cLeft != 'F' && cLeft != 'L' && cLeft != '.') return false;
        if (cRight != '-' && cRight != 'J' && cRight != '7' && cRight != '.') return false;
        return true;
    }

    private boolean checkVert(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp!='|' && cUp!='7' && cUp!='F' && cUp!='.') return false;
        if (cDown!='|' && cDown!='L' && cDown!='J' && cDown!='.') return false;
        if (cLeft=='-') return false;
        if (cLeft=='F') return false;
        if (cLeft=='L') return false;
        if (cRight=='-') return false;
        if (cRight=='7') return false;
        if (cRight=='J') return false;
        return true;
    }

    private boolean checkF(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp=='|') return false;
        if (cUp=='7') return false;
        if (cUp=='F') return false;
        if (cDown!='|' && cDown!='L' && cDown!='J' && cDown!='.') return false;
        if (cLeft=='-') return false;
        if (cLeft=='F') return false;
        if (cLeft=='L') return false;
        if (cRight!='-' && cRight!='J' && cRight!='7' && cRight!='.') return false;
        return true;
    }

    private boolean checkJ(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cDown=='|') return false;
        if (cDown=='L') return false;
        if (cDown=='J') return false;
        if (cUp!='|' && cUp!='7' && cUp!='F' && cUp!='.') return false;
        if (cRight=='-') return false;
        if (cRight=='7') return false;
        if (cRight=='J') return false;
        if (cLeft!='-' && cLeft!='F' && cLeft!='L' && cLeft!='.') return false;
        return true;
    }

    private boolean checkL(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cDown=='|') return false;
        if (cDown=='L') return false;
        if (cDown=='J') return false;
        if (cUp!='|' && cUp!='7' && cUp!='F' && cUp!='.') return false;
        if (cLeft=='-') return false;
        if (cLeft=='F') return false;
        if (cLeft=='L') return false;
        if (cRight!='-' && cRight!='J' && cRight!='7' && cRight!='.') return false;
        return true;
    }

    private boolean check7(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp=='|') return false;
        if (cUp=='7') return false;
        if (cUp=='F') return false;
        if (cDown!='|' && cDown!='L' && cDown!='J' && cDown!='.') return false;
        if (cRight=='-') return false;
        if (cRight=='7') return false;
        if (cRight=='J') return false;
        if (cLeft!='-' && cLeft!='F' && cLeft!='L' && cLeft!='.') return false;
        return true;
    }


    private int obstructions(final CharMatrix grid, final Position p)
    {
        return (int) Arrays.stream(Direction.values()).filter(d -> grid.at(p.updated(d)) == '#').count();
    }

    private int unknown(final CharMatrix grid, final Position p)
    {
        return (int) Arrays.stream(Direction.values()).filter(d -> grid.at(p.updated(d)) == '.').count();
    }
}
